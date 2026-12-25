package com.yazilimdogrulama;

import org.junit.jupiter.api.Tag;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpServer;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** Integration test: gerçek HTTP sunucusu ayağa kalkar, API uçtan uca çağrılır. */
class AnalyzeEndpointIT {

    private static HttpServer server;
    private static String base;
    private static final HttpClient CLIENT = HttpClient.newHttpClient();
    private static final ObjectMapper JSON = new ObjectMapper();

    @BeforeAll
    static void start() throws Exception {
        server = Main.createServer(0);
        server.start();
        base = "http://localhost:" + server.getAddress().getPort();
    }

    @AfterAll
    static void stop() {
        server.stop(0);
    }

    private HttpResponse<String> post(String path, String json) throws Exception {
        return CLIENT.send(HttpRequest.newBuilder(URI.create(base + path))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json)).build(),
                HttpResponse.BodyHandlers.ofString());
    }

    @Test
    @Tag("G-37")
    void healthEndpointCalisir() throws Exception {
        HttpResponse<String> res = CLIENT.send(
                HttpRequest.newBuilder(URI.create(base + "/health")).build(),
                HttpResponse.BodyHandlers.ofString());
        assertEquals(200, res.statusCode());
        assertEquals("UP", JSON.readTree(res.body()).get("status").asText());
        assertTrue(JSON.readTree(res.body()).hasNonNull("version"), "health yanitinda surum olmali");
    }

    @Test
    @Tag("G-18")
    void supheliMesajYuksekRiskDoner() throws Exception {
        String msg = "{\"text\":\"Tebrikler 50.000 TL kazandınız, hemen banka bilgilerinizi girin\"}";
        HttpResponse<String> res = post("/analyze", msg);
        assertEquals(200, res.statusCode());
        JsonNode body = JSON.readTree(res.body());
        assertEquals(80, body.get("score").asInt());
        assertEquals("YUKSEK", body.get("level").asText());
        assertEquals(3, body.get("reasons").size());
        assertEquals(3, body.get("signals").size());
        assertEquals("R1", body.get("signals").get(0).get("id").asText());
        assertEquals(30, body.get("signals").get(0).get("points").asInt());
    }

    @Test
    void zararsizMesajDusukRiskDoner() throws Exception {
        HttpResponse<String> res = post("/analyze", "{\"text\":\"Merhaba, yarin gorusuruz\"}");
        assertEquals(200, res.statusCode());
        assertEquals("DUSUK", JSON.readTree(res.body()).get("level").asText());
    }

    @Test
    @Tag("G-19")
    void bosMetinde400Doner() throws Exception {
        HttpResponse<String> res = post("/analyze", "{\"text\":\"\"}");
        assertEquals(400, res.statusCode());
        assertTrue(JSON.readTree(res.body()).has("error"));
    }

    @Test
    @Tag("G-19")
    void gecersizJsondaVeyaMetinYoksa400Doner() throws Exception {
        assertEquals(400, post("/analyze", "{bozuk").statusCode());
        assertEquals(400, post("/analyze", "{}").statusCode());
    }

    @Test
    @Tag("G-20")
    void getIleAnalyzeCagrilirsa405Doner() throws Exception {
        HttpResponse<String> res = CLIENT.send(
                HttpRequest.newBuilder(URI.create(base + "/analyze")).GET().build(),
                HttpResponse.BodyHandlers.ofString());
        assertEquals(405, res.statusCode());
    }

    @Test
    void semasizKisaBaglantiVeAceleYuksekRiskVerir() throws Exception {
        JsonNode r = JSON.readTree(post("/analyze", "{\"text\":\"Hemen tıklayın: bit.ly/abc123\"}").body());
        assertEquals(60, r.get("score").asInt());
        assertEquals("YUKSEK", r.get("level").asText());
        assertEquals("R3", r.get("signals").get(0).get("id").asText());
        assertEquals("R4", r.get("signals").get(1).get("id").asText());
        assertEquals("R11", r.get("signals").get(2).get("id").asText());
    }

    @Test
    void semasizRiskliAlanAdiYakalanir() throws Exception {
        JsonNode r = JSON.readTree(post("/analyze", "{\"text\":\"paypal-giris.xyz\"}").body());
        assertEquals(55, r.get("score").asInt());
        assertEquals("R4", r.get("signals").get(0).get("id").asText());
        assertEquals("R16", r.get("signals").get(1).get("id").asText());
    }
}
