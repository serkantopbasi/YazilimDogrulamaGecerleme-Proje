package com.yazilimdogrulama;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpServer;
import com.yazilimdogrulama.aciklama.Explainer;
import com.yazilimdogrulama.agent.LlmClient;
import com.yazilimdogrulama.gecmis.HistoryRepository;
import com.yazilimdogrulama.izleme.LinkTracer;
import com.yazilimdogrulama.izleme.RateLimiter;
import com.yazilimdogrulama.izleme.UrlGuard;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** /feedback, /feedback/export, /stats ve /explain uçları: gerçek sunucu ve H2, sahte LLM. */
class OzellikEndpointIT {

    private static final ObjectMapper JSON = new ObjectMapper();
    private static final String TOKEN = "test-anahtari";

    private final HttpClient http = HttpClient.newHttpClient();
    private final String client = UUID.randomUUID().toString();
    private HttpServer server;

    private void start(LlmClient llm, String token) throws IOException {
        server = Main.createServer(0, HistoryRepository.inMemory(), new LinkTracer(UrlGuard.strict()),
                new RateLimiter(10, 60_000), new RateLimiter(120, 60_000),
                llm == null ? null : new Explainer(llm), token);
        server.start();
    }

    @AfterEach
    void stop() {
        if (server != null) server.stop(0);
    }

    private HttpResponse<String> send(String method, String path, String body, String... headers) throws Exception {
        var request = HttpRequest.newBuilder(URI.create("http://localhost:" + server.getAddress().getPort() + path))
                .method(method, body == null ? HttpRequest.BodyPublishers.noBody() : HttpRequest.BodyPublishers.ofString(body))
                .header("X-Client-Id", client);
        if (headers.length > 0) request.headers(headers);
        return http.send(request.build(), HttpResponse.BodyHandlers.ofString());
    }

    private static String feedback(String text, String verdict) {
        return "{\"text\":\"" + text + "\",\"verdict\":\"" + verdict + "\"}";
    }

    @Test
    @Tag("G-46")
    @Tag("G-47")
    void bildirimKaydedilirVeAnahtarlaDisaAktarilir() throws Exception {
        start(null, TOKEN);
        assertEquals(204, send("POST", "/feedback", feedback("hemen 123456", "DOLANDIRICILIK")).statusCode());
        assertEquals(204, send("POST", "/feedback", feedback("merhaba", "GUVENLI")).statusCode());

        var export = send("GET", "/feedback/export", null, "X-Admin-Token", TOKEN);

        assertEquals(200, export.statusCode());
        assertEquals("# etiket\tmesaj\nD\themen [sayı]\nG\tmerhaba\n", export.body());
    }

    @Test
    @Tag("G-47")
    void anahtarsizVeyaYanlisAnahtarlaDisaAktarimYok() throws Exception {
        start(null, TOKEN);
        assertEquals(404, send("GET", "/feedback/export", null).statusCode());
        assertEquals(404, send("GET", "/feedback/export", null, "X-Admin-Token", "yanlis").statusCode());
        assertEquals(405, send("DELETE", "/feedback/export", null).statusCode());
        stop();

        start(null, null);
        assertEquals(404, send("GET", "/feedback/export", null, "X-Admin-Token", TOKEN).statusCode());
    }

    @Test
    @Tag("G-46")
    void gecersizBildirimlerReddedilirVeSinirVardir() throws Exception {
        start(null, TOKEN);
        assertEquals(400, send("POST", "/feedback", feedback("x", "BELKI")).statusCode());
        assertEquals(400, send("POST", "/feedback", "{\"verdict\":\"GUVENLI\"}").statusCode());
        assertEquals(400, send("POST", "/feedback", "bozuk{").statusCode());
        assertEquals(413, send("POST", "/feedback", feedback("a".repeat(70_000), "GUVENLI")).statusCode());
        assertEquals(405, send("GET", "/feedback", null).statusCode());
        assertEquals(204, send("OPTIONS", "/feedback", null).statusCode());
        int last = 0;
        for (int i = 0; i < 20; i++) last = send("POST", "/feedback", feedback("x", "GUVENLI")).statusCode();
        assertEquals(429, last);
    }

    @Test
    @Tag("G-48")
    void istatistikGecmistenHesaplanirVeSilinincesifirlanir() throws Exception {
        start(null, null);
        send("POST", "/analyze", "{\"text\":\"hemen\"}");
        send("POST", "/analyze", "{\"text\":\"hemen tıkla http://a.xyz\"}");

        JsonNode stats = JSON.readTree(send("GET", "/stats", null).body());

        assertEquals(2, stats.get("total").asInt());
        assertEquals(1, stats.get("levels").get("ORTA").asInt());
        assertEquals("R3", stats.get("rules").get(0).get("id").asText());
        assertEquals(2, stats.get("rules").get(0).get("count").asInt());
        send("DELETE", "/history", null);
        assertEquals(0, JSON.readTree(send("GET", "/stats", null).body()).get("total").asInt());
        assertEquals(405, send("POST", "/stats", "{}").statusCode());
        assertEquals(204, send("OPTIONS", "/stats", null).statusCode());
    }

    @Test
    @Tag("G-49")
    void aciklamaPuaniDegistirmeden() throws Exception {
        start((system, user) -> "Acele ettiriyor.", null);

        var response = send("POST", "/explain", "{\"text\":\"hemen\"}");

        assertEquals(200, response.statusCode());
        assertEquals("Acele ettiriyor.", JSON.readTree(response.body()).get("explanation").asText());
        assertEquals(0, JSON.readTree(send("GET", "/stats", null).body()).get("total").asInt());
        assertEquals(400, send("POST", "/explain", "{}").statusCode());
    }

    @Test
    @Tag("G-49")
    void aciklamaKapaliHataliVeSinirli() throws Exception {
        start(null, null);
        assertEquals(503, send("POST", "/explain", "{\"text\":\"a\"}").statusCode());
        stop();

        start((system, user) -> {
            throw new IOException("kota");
        }, null);
        var failed = send("POST", "/explain", "{\"text\":\"a\"}");
        assertEquals(502, failed.statusCode());
        assertTrue(failed.body().contains("alınamadı"), failed.body());
        for (int i = 0; i < 4; i++) send("POST", "/explain", "{\"text\":\"a\"}");
        assertEquals(429, send("POST", "/explain", "{\"text\":\"a\"}").statusCode());
    }
}
