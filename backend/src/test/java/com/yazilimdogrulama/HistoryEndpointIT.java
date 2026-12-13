package com.yazilimdogrulama;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpServer;
import com.yazilimdogrulama.gecmis.HistoryRepository;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Integration test: gerçek HTTP sunucusu + gerçek H2 veritabanı ile /history uç noktaları. */
class HistoryEndpointIT {

    private static final HttpClient CLIENT = HttpClient.newHttpClient();
    private static final ObjectMapper JSON = new ObjectMapper();

    private HttpServer server;
    private String base;

    @BeforeEach
    void start() throws Exception {
        server = Main.createServer(0, HistoryRepository.inMemory());
        server.start();
        base = "http://localhost:" + server.getAddress().getPort();
    }

    @AfterEach
    void stop() {
        server.stop(0);
    }

    private HttpResponse<String> send(String method, String path, String body) throws Exception {
        var builder = HttpRequest.newBuilder(URI.create(base + path)).header("Content-Type", "application/json");
        builder.method(method, body == null ? HttpRequest.BodyPublishers.noBody()
                : HttpRequest.BodyPublishers.ofString(body));
        return CLIENT.send(builder.build(), HttpResponse.BodyHandlers.ofString());
    }

    private JsonNode gecmis() throws Exception {
        return JSON.readTree(send("GET", "/history", null).body());
    }

    @Test
    void baslangictaGecmisBos() throws Exception {
        assertEquals(200, send("GET", "/history", null).statusCode());
        assertEquals(0, gecmis().size());
    }

    @Test
    void analizYapilincaGecmiseKaydedilir() throws Exception {
        send("POST", "/analyze", "{\"text\":\"Ödül kazandınız, hemen girin\"}");

        JsonNode h = gecmis();
        assertEquals(1, h.size());
        assertEquals("Ödül kazandınız, hemen girin", h.get(0).get("summary").asText());
        assertEquals(45, h.get(0).get("score").asInt());
        assertEquals("ORTA", h.get(0).get("level").asText());
        assertTrue(h.get(0).hasNonNull("createdAt"));
    }

    @Test
    void gecmisteTamMetinDegilIlk80KarakterVardir() throws Exception {
        String uzun = "hemen ".repeat(50).strip();
        send("POST", "/analyze", "{\"text\":\"" + uzun + "\"}");

        assertEquals(80, gecmis().get(0).get("summary").asText().length());
    }

    @Test
    void hataliIstekGecmiseYazilmaz() throws Exception {
        send("POST", "/analyze", "{\"text\":\"\"}");
        send("POST", "/analyze", "{bozuk");

        assertEquals(0, gecmis().size());
    }

    @Test
    void enYeniAnalizListeninBasindadir() throws Exception {
        send("POST", "/analyze", "{\"text\":\"birinci mesaj\"}");
        send("POST", "/analyze", "{\"text\":\"ikinci mesaj\"}");

        assertEquals("ikinci mesaj", gecmis().get(0).get("summary").asText());
    }

    @Test
    void deleteGecmisiTemizler() throws Exception {
        send("POST", "/analyze", "{\"text\":\"hemen\"}");

        assertEquals(204, send("DELETE", "/history", null).statusCode());
        assertEquals(0, gecmis().size());
    }

    @Test
    void desteklenmeyenYontemde405Doner() throws Exception {
        assertEquals(405, send("POST", "/history", "{}").statusCode());
    }
}
