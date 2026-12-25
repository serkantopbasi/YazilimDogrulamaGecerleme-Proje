package com.yazilimdogrulama;

import org.junit.jupiter.api.Tag;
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

    private static final String BEN = "11111111-1111-1111-1111-111111111111";
    private static final String BASKASI = "22222222-2222-2222-2222-222222222222";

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
        return send(BEN, method, path, body);
    }

    private HttpResponse<String> send(String client, String method, String path, String body) throws Exception {
        var builder = HttpRequest.newBuilder(URI.create(base + path)).header("Content-Type", "application/json");
        if (client != null) builder.header("X-Client-Id", client);
        builder.method(method, body == null ? HttpRequest.BodyPublishers.noBody()
                : HttpRequest.BodyPublishers.ofString(body));
        return CLIENT.send(builder.build(), HttpResponse.BodyHandlers.ofString());
    }

    private JsonNode gecmis() throws Exception {
        return JSON.readTree(send("GET", "/history", null).body());
    }

    @Test
    @Tag("G-23")
    void baslangictaGecmisBos() throws Exception {
        assertEquals(200, send("GET", "/history", null).statusCode());
        assertEquals(0, gecmis().size());
    }

    @Test
    @Tag("G-21")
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
    @Tag("G-21")
    void gecmisteTamMetinDegilIlk80KarakterVardir() throws Exception {
        String uzun = "hemen ".repeat(50).strip();
        send("POST", "/analyze", "{\"text\":\"" + uzun + "\"}");

        assertEquals(80, gecmis().get(0).get("summary").asText().length());
    }

    @Test
    @Tag("G-21")
    void hataliIstekGecmiseYazilmaz() throws Exception {
        send("POST", "/analyze", "{\"text\":\"\"}");
        send("POST", "/analyze", "{bozuk");

        assertEquals(0, gecmis().size());
    }

    @Test
    @Tag("G-23")
    void enYeniAnalizListeninBasindadir() throws Exception {
        send("POST", "/analyze", "{\"text\":\"birinci mesaj\"}");
        send("POST", "/analyze", "{\"text\":\"ikinci mesaj\"}");

        assertEquals("ikinci mesaj", gecmis().get(0).get("summary").asText());
    }

    @Test
    @Tag("G-24")
    void deleteGecmisiTemizler() throws Exception {
        send("POST", "/analyze", "{\"text\":\"hemen\"}");

        assertEquals(204, send("DELETE", "/history", null).statusCode());
        assertEquals(0, gecmis().size());
    }

    @Test
    @Tag("G-24")
    void desteklenmeyenYontemde405Doner() throws Exception {
        assertEquals(405, send("POST", "/history", "{}").statusCode());
    }

    @Test
    @Tag("G-22")
    void baskasiGecmisimiGoremez() throws Exception {
        send("POST", "/analyze", "{\"text\":\"gizli mesaj\"}");

        assertEquals(0, JSON.readTree(send(BASKASI, "GET", "/history", null).body()).size());
    }

    @Test
    @Tag("G-22")
    void baskasiGecmisimiSilemez() throws Exception {
        send("POST", "/analyze", "{\"text\":\"kalmali\"}");

        send(BASKASI, "DELETE", "/history", null);
        send(null, "DELETE", "/history", null);

        assertEquals(1, gecmis().size());
    }

    @Test
    @Tag("G-22")
    void kimliksizVeyaGecersizKimlikliAnalizKaydedilmez() throws Exception {
        assertEquals(200, send(null, "POST", "/analyze", "{\"text\":\"hemen\"}").statusCode());
        assertEquals(200, send("abc", "POST", "/analyze", "{\"text\":\"hemen\"}").statusCode());

        assertEquals("[]", send(null, "GET", "/history", null).body());
        assertEquals("[]", send("abc", "GET", "/history", null).body());
    }

    @Test
    void onIstekKimlikBasliginaIzinVerir() throws Exception {
        var res = send(null, "OPTIONS", "/history", null);

        assertEquals(204, res.statusCode());
        assertTrue(res.headers().firstValue("Access-Control-Allow-Headers").orElse("").contains("X-Client-Id"));
    }

    @Test
    @Tag("G-25")
    void tekKayitSilinir() throws Exception {
        send("POST", "/analyze", "{\"text\":\"birinci\"}");
        send("POST", "/analyze", "{\"text\":\"ikinci\"}");
        long id = gecmis().get(1).get("id").asLong();

        assertEquals(204, send("DELETE", "/history/" + id, null).statusCode());

        assertEquals(1, gecmis().size());
        assertEquals("ikinci", gecmis().get(0).get("summary").asText());
    }

    @Test
    @Tag("G-25")
    void baskasininKaydiniSilmeDenemesi404DonerVeKayitKalir() throws Exception {
        send("POST", "/analyze", "{\"text\":\"benim\"}");
        long id = gecmis().get(0).get("id").asLong();

        assertEquals(404, send(BASKASI, "DELETE", "/history/" + id, null).statusCode());
        assertEquals(404, send(null, "DELETE", "/history/" + id, null).statusCode());
        assertEquals(1, gecmis().size());
    }

    @Test
    @Tag("G-25")
    void gecersizAltYolGecmisiSilmez() throws Exception {
        send("POST", "/analyze", "{\"text\":\"kalmali\"}");

        assertEquals(404, send("DELETE", "/history/abc", null).statusCode());
        assertEquals(404, send("DELETE", "/historyx", null).statusCode());
        assertEquals(1, gecmis().size());
    }

    @Test
    @Tag("G-26")
    void csvYalnizcaKendiKayitlariniIcerir() throws Exception {
        send("POST", "/analyze", "{\"text\":\"benim mesajim\"}");
        send(BASKASI, "POST", "/analyze", "{\"text\":\"onun mesaji\"}");

        var res = send("GET", "/history/csv", null);

        assertEquals(200, res.statusCode());
        assertTrue(res.headers().firstValue("Content-Type").orElse("").startsWith("text/csv"));
        assertTrue(res.body().contains("benim mesajim"));
        assertTrue(!res.body().contains("onun mesaji"));
    }
}
