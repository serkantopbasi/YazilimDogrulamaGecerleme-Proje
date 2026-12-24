package com.yazilimdogrulama;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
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

    /** İstek gövdesi sınırı. 5000 karakterin en uzun JSON kaçışlı hali (~30 KB) rahatça sığar. */
    static final int MAX_BODY_BYTES = 64 * 1024;
    /** Sınırı aşan gövde yanıt verilmeden önce en fazla bu kadar okunup atılır; yoksa istemci 413 yerine kopma görür. */
    private static final long MAX_DRAIN_BYTES = 10L * 1024 * 1024;

    private static final class BodyTooLargeException extends IOException {}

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
        // IP başına dakikada 120 analiz: elle kullanım için bol, otomatik yüklenmeyi durdurur
        return createServer(port, history, tracer, traceLimit, new RateLimiter(120, 60_000));
    }

    public static HttpServer createServer(int port, HistoryRepository history, LinkTracer tracer, RateLimiter traceLimit,
            RateLimiter analyzeLimit) throws IOException {
        RiskAnalyzer analyzer = RiskAnalyzer.withDefaultRules();
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        route(server, "/health", ex -> {
            if (exactPath(ex, "/health")) send(ex, 200, Map.of("status", "UP", "version", VERSION));
        });

        route(server, "/analyze", ex -> {
            if (!exactPath(ex, "/analyze")) return;
            if ("OPTIONS".equals(ex.getRequestMethod())) {
                send(ex, 204, null);
                return;
            }
            if (!"POST".equals(ex.getRequestMethod())) {
                send(ex, 405, Map.of("error", "Sadece POST desteklenir"));
                return;
            }
            if (!analyzeLimit.allow(clientIp(ex))) {
                send(ex, 429, Map.of("error", "Çok fazla analiz isteği. Biraz bekleyip tekrar dene."));
                return;
            }
            try {
                JsonNode body = readJson(ex);
                String text = stringField(body, "text");
                JsonNode follow = body.path("followLinks");
                if (!follow.isMissingNode() && !follow.isBoolean()) {
                    throw new IllegalArgumentException("followLinks true veya false olmali");
                }
                AnalysisResult result = analyzer.analyze(text);
                if (follow.asBoolean(false)) {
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
            } catch (BodyTooLargeException e) {
                sendTooLarge(ex);
            } catch (IOException e) {
                send(ex, 400, Map.of("error", "Gecersiz JSON"));
            }
        });

        route(server, "/trace", ex -> {
            if (!exactPath(ex, "/trace")) return;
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
                String url = stringField(readJson(ex), "url");
                TraceResult result = tracer.trace(url);
                send(ex, 200, result);
            } catch (UrlGuard.UnsafeUrlException | IllegalArgumentException e) {
                send(ex, 400, Map.of("error", e.getMessage()));
            } catch (BodyTooLargeException e) {
                sendTooLarge(ex);
            } catch (IOException e) {
                send(ex, 400, Map.of("error", "Gecersiz JSON"));
            }
        });

        route(server, "/history", ex -> {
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

    /** Beklenmeyen bir hatada bağlantı yanıtsız kalmaz: hata günlüğe yazılır ve 500 döner. */
    private static void route(HttpServer server, String path, HttpHandler handler) {
        server.createContext(path, ex -> {
            try {
                handler.handle(ex);
            } catch (RuntimeException | StackOverflowError e) {
                System.err.println("Beklenmeyen hata " + ex.getRequestMethod() + " " + path + ": " + e);
                send(ex, 500, Map.of("error", "Beklenmeyen bir hata oluştu"));
            }
        });
    }

    /** createContext önek eşleşmesi yapar ("/analyzeXYZ" de gelir); tam yol değilse 404 gönderir. */
    private static boolean exactPath(HttpExchange ex, String path) throws IOException {
        if (path.equals(ex.getRequestURI().getPath())) return true;
        send(ex, 404, Map.of("error", "Bulunamadi"));
        return false;
    }

    private static JsonNode readJson(HttpExchange ex) throws IOException {
        byte[] body = ex.getRequestBody().readNBytes(MAX_BODY_BYTES + 1);
        if (body.length > MAX_BODY_BYTES) throw new BodyTooLargeException();
        return JSON.readTree(body);
    }

    private static void sendTooLarge(HttpExchange ex) throws IOException {
        byte[] buffer = new byte[8192];
        long drained = 0;
        for (int n; drained < MAX_DRAIN_BYTES && (n = ex.getRequestBody().read(buffer)) >= 0; drained += n) {}
        send(ex, 413, Map.of("error", "Istek govdesi cok buyuk"));
    }

    /** Alan yoksa veya null ise null; metin değilse (sayı, nesne, dizi) hata. */
    private static String stringField(JsonNode body, String name) {
        if (!body.hasNonNull(name)) return null;
        if (!body.get(name).isTextual()) throw new IllegalArgumentException(name + " alani metin olmali");
        return body.get(name).asText();
    }

    /**
     * İstemci adresi (istek sınırı anahtarı). Render'ın önündeki Cloudflare gerçek adresi CF-Connecting-IP başlığında
     * verir ve istemcinin yazdığı değerin üzerine yazar. X-Forwarded-For'un son girdisi Render'da her istekte değişen
     * bir vekil olduğu için sınır işlemiyordu; o yalnızca başlık yoksa (yerel, başka vekil) kullanılır.
     */
    private static String clientIp(HttpExchange ex) {
        String cloudflare = ex.getRequestHeaders().getFirst("CF-Connecting-IP");
        if (cloudflare != null && !cloudflare.isBlank()) return cloudflare.strip();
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
