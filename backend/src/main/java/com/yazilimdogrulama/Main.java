package com.yazilimdogrulama;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import com.yazilimdogrulama.analiz.AnalysisResult;
import com.yazilimdogrulama.analiz.RiskAnalyzer;
import com.yazilimdogrulama.gecmis.HistoryCsv;
import com.yazilimdogrulama.gecmis.HistoryRepository;
import com.yazilimdogrulama.izleme.LinkTracer;
import com.yazilimdogrulama.izleme.RateLimiter;
import com.yazilimdogrulama.izleme.TraceResult;
import com.yazilimdogrulama.izleme.UrlGuard;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

public class Main {

    private static final ObjectMapper JSON = new ObjectMapper();
    /** İzin verilen frontend adresi (canlıda ALLOWED_ORIGIN ile daraltılır, varsayılan: hepsi). */
    private static final String ALLOWED_ORIGIN = System.getenv().getOrDefault("ALLOWED_ORIGIN", "*");
    /** Canlıda Render'ın verdiği commit; deploy sonrası doğrulamada kullanılır. */
    private static final String VERSION = System.getenv().getOrDefault("RENDER_GIT_COMMIT", "dev");

    /** Tarayıcının ürettiği anonim kimlik (UUID). Geçmiş bu kimliğe göre ayrılır. */
    private static final Pattern CLIENT_ID =
            Pattern.compile("[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}");

    /** Geçerli X-Client-Id yoksa null: analiz yapılır ama kaydedilmez, geçmiş boş görünür. */
    private static String clientId(HttpExchange ex) {
        String id = ex.getRequestHeaders().getFirst("X-Client-Id");
        return id != null && CLIENT_ID.matcher(id).matches() ? id.toLowerCase() : null;
    }

    /** Veritabanı adresi: DB_URL ortam değişkeni (ör. jdbc:h2:file:./data/gecmis), yoksa bellek içi. */
    private static HistoryRepository defaultHistory() {
        String url = System.getenv("DB_URL");
        return url == null || url.isBlank() ? HistoryRepository.inMemory() : new HistoryRepository(url);
    }

    public static HttpServer createServer(int port) throws IOException {
        return createServer(port, defaultHistory());
    }

    public static HttpServer createServer(int port, HistoryRepository history) throws IOException {
        // Canlı ayar: katı SSRF koruması, IP başına dakikada 10 izleme isteği
        return createServer(port, history, new LinkTracer(UrlGuard.strict()), new RateLimiter(10, 60_000));
    }

    public static HttpServer createServer(int port, HistoryRepository history, LinkTracer tracer, RateLimiter traceLimit)
            throws IOException {
        RiskAnalyzer analyzer = RiskAnalyzer.withDefaultRules();
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        server.createContext("/health", ex -> send(ex, 200, Map.of("status", "UP", "version", VERSION)));

        server.createContext("/analyze", ex -> {
            if ("OPTIONS".equals(ex.getRequestMethod())) {
                send(ex, 204, null);
                return;
            }
            if (!"POST".equals(ex.getRequestMethod())) {
                send(ex, 405, Map.of("error", "Sadece POST desteklenir"));
                return;
            }
            try {
                JsonNode body = JSON.readTree(ex.getRequestBody());
                String text = body.hasNonNull("text") ? body.get("text").asText() : null;
                AnalysisResult result = analyzer.analyze(text);
                if (body.path("followLinks").asBoolean(false)) {
                    // İsteğe bağlı: bağlantılar izlenir. İzleme sınırına tabidir, geçmişe ikinci kayıt yazılmaz.
                    if (!traceLimit.allow(clientIp(ex))) {
                        send(ex, 429, Map.of("error", "Çok fazla izleme isteği. Biraz bekleyip tekrar dene."));
                        return;
                    }
                    send(ex, 200, LinkedAnalysis.of(result, tracer));
                    return;
                }
                String client = clientId(ex);
                if (client != null) history.save(client, text, result.score(), result.level().name());
                send(ex, 200, result);
            } catch (IllegalArgumentException e) {
                send(ex, 400, Map.of("error", e.getMessage()));
            } catch (IOException e) {
                send(ex, 400, Map.of("error", "Gecersiz JSON"));
            }
        });

        server.createContext("/trace", ex -> {
            if ("OPTIONS".equals(ex.getRequestMethod())) {
                send(ex, 204, null);
                return;
            }
            if (!"POST".equals(ex.getRequestMethod())) {
                send(ex, 405, Map.of("error", "Sadece POST desteklenir"));
                return;
            }
            if (!traceLimit.allow(clientIp(ex))) {
                send(ex, 429, Map.of("error", "Çok fazla izleme isteği. Biraz bekleyip tekrar dene."));
                return;
            }
            try {
                JsonNode body = JSON.readTree(ex.getRequestBody());
                String url = body.hasNonNull("url") ? body.get("url").asText() : null;
                TraceResult result = tracer.trace(url);
                send(ex, 200, result);
            } catch (UrlGuard.UnsafeUrlException e) {
                send(ex, 400, Map.of("error", e.getMessage()));
            } catch (IOException e) {
                send(ex, 400, Map.of("error", "Gecersiz JSON"));
            }
        });

        server.createContext("/history", ex -> {
            String client = clientId(ex);
            // createContext önek eşleşmesi yapar; alt yol açıkça ayrılmazsa /history/5 tüm geçmişi silerdi.
            String rest = ex.getRequestURI().getPath().substring("/history".length());
            String method = ex.getRequestMethod();
            if ("OPTIONS".equals(method)) {
                send(ex, 204, null);
            } else if (rest.isEmpty()) {
                switch (method) {
                    case "GET" -> send(ex, 200, client == null ? List.of() : history.latest(client, 50));
                    case "DELETE" -> {
                        if (client != null) history.clear(client);
                        send(ex, 204, null);
                    }
                    default -> send(ex, 405, Map.of("error", "Sadece GET ve DELETE desteklenir"));
                }
            } else if (rest.equals("/csv")) {
                if (!"GET".equals(method)) {
                    send(ex, 405, Map.of("error", "Sadece GET desteklenir"));
                    return;
                }
                sendCsv(ex, HistoryCsv.of(client == null ? List.of() : history.latest(client, 50)));
            } else if (rest.matches("/\\d{1,18}")) {
                if (!"DELETE".equals(method)) {
                    send(ex, 405, Map.of("error", "Sadece DELETE desteklenir"));
                } else if (client != null && history.delete(client, Long.parseLong(rest.substring(1)))) {
                    send(ex, 204, null);
                } else {
                    send(ex, 404, Map.of("error", "Kayit bulunamadi"));
                }
            } else {
                send(ex, 404, Map.of("error", "Bulunamadi"));
            }
        });
        return server;
    }

    /**
     * İstemci adresi. Render gibi bir vekilin arkasında vekilin eklediği son X-Forwarded-For girdisi kullanılır
     * (ilk girdi istemci tarafından sahte yazılabilir).
     */
    private static String clientIp(HttpExchange ex) {
        String forwarded = ex.getRequestHeaders().getFirst("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            String[] parts = forwarded.split(",");
            return parts[parts.length - 1].strip();
        }
        return ex.getRemoteAddress().getAddress().getHostAddress();
    }

    private static void sendCsv(HttpExchange ex, String csv) throws IOException {
        byte[] bytes = csv.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().add("Access-Control-Allow-Origin", ALLOWED_ORIGIN);
        ex.getResponseHeaders().add("Content-Type", "text/csv; charset=utf-8");
        ex.getResponseHeaders().add("Content-Disposition", "attachment; filename=\"guvenlinet-gecmis.csv\"");
        ex.sendResponseHeaders(200, bytes.length);
        ex.getResponseBody().write(bytes);
        ex.close();
    }

    private static void send(HttpExchange ex, int status, Object body) throws IOException {
        ex.getResponseHeaders().add("Access-Control-Allow-Origin", ALLOWED_ORIGIN);
        ex.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, POST, DELETE, OPTIONS");
        ex.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type, X-Client-Id");
        if (body == null) {
            ex.sendResponseHeaders(status, -1);
        } else {
            byte[] bytes = JSON.writeValueAsString(body).getBytes(StandardCharsets.UTF_8);
            ex.getResponseHeaders().add("Content-Type", "application/json; charset=utf-8");
            ex.sendResponseHeaders(status, bytes.length);
            ex.getResponseBody().write(bytes);
        }
        ex.close();
    }

    public static void main(String[] args) throws IOException {
        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
        createServer(port).start();
        System.out.println("GuvenliNet backend calisiyor: http://localhost:" + port);
    }
}
