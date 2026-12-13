package com.yazilimdogrulama;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import com.yazilimdogrulama.analiz.AnalysisResult;
import com.yazilimdogrulama.analiz.RiskAnalyzer;
import com.yazilimdogrulama.gecmis.HistoryRepository;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Map;

public class Main {

    private static final ObjectMapper JSON = new ObjectMapper();
    /** İzin verilen frontend adresi (canlıda ALLOWED_ORIGIN ile daraltılır, varsayılan: hepsi). */
    private static final String ALLOWED_ORIGIN = System.getenv().getOrDefault("ALLOWED_ORIGIN", "*");
    /** Canlıda Render'ın verdiği commit; deploy sonrası doğrulamada kullanılır. */
    private static final String VERSION = System.getenv().getOrDefault("RENDER_GIT_COMMIT", "dev");

    /** Veritabanı adresi: DB_URL ortam değişkeni (ör. jdbc:h2:file:./data/gecmis), yoksa bellek içi. */
    private static HistoryRepository defaultHistory() {
        String url = System.getenv("DB_URL");
        return url == null || url.isBlank() ? HistoryRepository.inMemory() : new HistoryRepository(url);
    }

    public static HttpServer createServer(int port) throws IOException {
        return createServer(port, defaultHistory());
    }

    public static HttpServer createServer(int port, HistoryRepository history) throws IOException {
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
                history.save(text, result.score(), result.level().name());
                send(ex, 200, result);
            } catch (IllegalArgumentException e) {
                send(ex, 400, Map.of("error", e.getMessage()));
            } catch (IOException e) {
                send(ex, 400, Map.of("error", "Gecersiz JSON"));
            }
        });

        server.createContext("/history", ex -> {
            switch (ex.getRequestMethod()) {
                case "OPTIONS" -> send(ex, 204, null);
                case "GET" -> send(ex, 200, history.latest(50));
                case "DELETE" -> {
                    history.clear();
                    send(ex, 204, null);
                }
                default -> send(ex, 405, Map.of("error", "Sadece GET ve DELETE desteklenir"));
            }
        });
        return server;
    }

    private static void send(HttpExchange ex, int status, Object body) throws IOException {
        ex.getResponseHeaders().add("Access-Control-Allow-Origin", ALLOWED_ORIGIN);
        ex.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, POST, DELETE, OPTIONS");
        ex.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");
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
