package com.yazilimdogrulama;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import com.yazilimdogrulama.analiz.AnalysisResult;
import com.yazilimdogrulama.analiz.RiskAnalyzer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Map;

public class Main {

    private static final ObjectMapper JSON = new ObjectMapper();

    public static HttpServer createServer(int port) throws IOException {
        RiskAnalyzer analyzer = RiskAnalyzer.withDefaultRules();
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        server.createContext("/health", ex -> send(ex, 200, Map.of("status", "UP")));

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
                send(ex, 200, result);
            } catch (IllegalArgumentException e) {
                send(ex, 400, Map.of("error", e.getMessage()));
            } catch (IOException e) {
                send(ex, 400, Map.of("error", "Gecersiz JSON"));
            }
        });
        return server;
    }

    private static void send(HttpExchange ex, int status, Object body) throws IOException {
        ex.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
        ex.getResponseHeaders().add("Access-Control-Allow-Methods", "POST, OPTIONS");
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
