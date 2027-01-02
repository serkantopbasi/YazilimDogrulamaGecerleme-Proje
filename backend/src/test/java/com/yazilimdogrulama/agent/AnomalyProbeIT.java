package com.yazilimdogrulama.agent;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.sun.net.httpserver.HttpServer;
import com.yazilimdogrulama.Main;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Tarama gerçek API'de aykırılık bulmamalı; bilerek bozuk bir sunucuda ise bulmalı. */
class AnomalyProbeIT {

    @Test
    @DisplayName("Gerçek API tüm özellik denetimlerini geçer")
    void gercekApiTemiz() throws Exception {
        HttpServer server = Main.createServer(0);
        server.start();
        try {
            AnomalyProbe.Report report = new AnomalyProbe("http://localhost:" + server.getAddress().getPort())
                    .probe(List.of("Ödül kazandınız, hemen giriş yapın: http://paypal-giris.xyz", "Merhaba"));

            assertEquals(List.of(), report.findings());
            assertEquals(17, report.checks());
        } finally {
            server.stop(0);
        }
    }

    @Test
    @DisplayName("Kararsız puan veren ve geçersiz isteği kabul eden sunucu raporlanır")
    void bozukSunucuRaporlanir() throws Exception {
        AtomicInteger request = new AtomicInteger();
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/analyze", ex -> {
            ex.getRequestBody().readAllBytes();
            int score = Math.max(0, 90 - request.incrementAndGet() * 10);
            byte[] body = ("{\"score\":" + score + ",\"level\":\"DUSUK\"}").getBytes(StandardCharsets.UTF_8);
            ex.sendResponseHeaders(200, body.length);
            ex.getResponseBody().write(body);
            ex.close();
        });
        server.start();
        try {
            List<String> findings = new AnomalyProbe("http://127.0.0.1:" + server.getAddress().getPort())
                    .probe(List.of("deneme")).findings();

            assertTrue(findings.stream().anyMatch(f -> f.contains("ayni girdi farkli puan")), findings.toString());
            assertTrue(findings.stream().anyMatch(f -> f.contains("puan/seviye uyumsuz")), findings.toString());
            assertTrue(findings.stream().anyMatch(f -> f.contains("bozuk JSON")), findings.toString());
        } finally {
            server.stop(0);
        }
    }
}
