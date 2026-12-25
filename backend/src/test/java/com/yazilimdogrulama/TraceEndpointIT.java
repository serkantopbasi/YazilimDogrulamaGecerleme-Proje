package com.yazilimdogrulama;

import org.junit.jupiter.api.Tag;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpServer;
import com.yazilimdogrulama.gecmis.HistoryRepository;
import com.yazilimdogrulama.izleme.LinkTracer;
import com.yazilimdogrulama.izleme.RateLimiter;
import com.yazilimdogrulama.izleme.UrlGuard;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Integration test: POST /trace uç noktası, gerçek HTTP sunucuları üzerinden. */
class TraceEndpointIT {

    private static final HttpClient CLIENT = HttpClient.newHttpClient();
    private static final ObjectMapper JSON = new ObjectMapper();

    private HttpServer hedef;
    private HttpServer api;
    private String hedefUrl;

    @BeforeEach
    void start() throws Exception {
        hedef = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        hedef.createContext("/kisa", ex -> {
            ex.getResponseHeaders().add("Location", "/asil");
            ex.sendResponseHeaders(302, -1);
            ex.close();
        });
        hedef.createContext("/asil", ex -> {
            ex.sendResponseHeaders(200, -1);
            ex.close();
        });
        hedef.start();
        hedefUrl = "http://127.0.0.1:" + hedef.getAddress().getPort();

        // Test için yerel hedefe izin veren koruma ve dakikada 3 istek sınırı
        api = Main.createServer(0, HistoryRepository.inMemory(),
                new LinkTracer(UrlGuard.permissiveForTests()), new RateLimiter(3, 60_000));
        api.start();
    }

    @AfterEach
    void stop() {
        api.stop(0);
        hedef.stop(0);
    }

    private HttpResponse<String> send(HttpServer server, String method, String body) throws Exception {
        String base = "http://localhost:" + server.getAddress().getPort();
        var builder = HttpRequest.newBuilder(URI.create(base + "/trace")).header("Content-Type", "application/json");
        builder.method(method, body == null ? HttpRequest.BodyPublishers.noBody()
                : HttpRequest.BodyPublishers.ofString(body));
        return CLIENT.send(builder.build(), HttpResponse.BodyHandlers.ofString());
    }

    @Test
    @Tag("G-30")
    void zinciriVeSonHedefiDoner() throws Exception {
        var res = send(api, "POST", "{\"url\":\"" + hedefUrl + "/kisa\"}");

        assertEquals(200, res.statusCode());
        JsonNode j = JSON.readTree(res.body());
        assertEquals(2, j.get("hops").size());
        assertEquals(302, j.get("hops").get(0).get("status").asInt());
        assertEquals(hedefUrl + "/asil", j.get("finalUrl").asText());
        assertEquals("TAMAM", j.get("outcome").asText());
        assertTrue(j.has("elapsedMs"));
        assertTrue(j.has("hostChanged"));
    }

    @Test
    @Tag("G-35")
    void gecersizAdresteIstekBasarisizOlur400() throws Exception {
        var res = send(api, "POST", "{\"url\":\"ftp://ornek.com\"}");

        assertEquals(400, res.statusCode());
        assertTrue(JSON.readTree(res.body()).get("error").asText().contains("http"));
    }

    @Test
    @Tag("G-35")
    void urlAlaniYoksa400Doner() throws Exception {
        assertEquals(400, send(api, "POST", "{}").statusCode());
    }

    @Test
    @Tag("G-35")
    void bozukJsonda400Doner() throws Exception {
        assertEquals(400, send(api, "POST", "{bozuk").statusCode());
    }

    @Test
    @Tag("G-35")
    void postDisindaYontem405Doner() throws Exception {
        assertEquals(405, send(api, "GET", null).statusCode());
    }

    @Test
    void optionsIstegi204Doner() throws Exception {
        assertEquals(204, send(api, "OPTIONS", null).statusCode());
    }

    @Test
    @Tag("G-36")
    void istekSiniriAsilinca429Doner() throws Exception {
        String govde = "{\"url\":\"" + hedefUrl + "/asil\"}";
        for (int i = 0; i < 3; i++) assertEquals(200, send(api, "POST", govde).statusCode());

        assertEquals(429, send(api, "POST", govde).statusCode());
    }

    @Test
    @Tag("G-34")
    void canliAyardaYerelAdresReddedilir() throws Exception {
        // Varsayılan (katı) koruma: localhost'a izleme isteği iç ağa erişim sayılır
        HttpServer canli = Main.createServer(0, HistoryRepository.inMemory());
        canli.start();
        try {
            var res = send(canli, "POST", "{\"url\":\"" + hedefUrl + "/asil\"}");
            assertEquals(400, res.statusCode());
            assertTrue(JSON.readTree(res.body()).get("error").asText().contains("izlen"));
        } finally {
            canli.stop(0);
        }
    }

    private JsonNode analiz(String metin, boolean izle) throws Exception {
        var req = HttpRequest.newBuilder(URI.create("http://localhost:" + api.getAddress().getPort() + "/analyze"))
                .POST(HttpRequest.BodyPublishers.ofString("{\"text\":\"" + metin + "\",\"followLinks\":" + izle + "}"))
                .build();
        return JSON.readTree(CLIENT.send(req, HttpResponse.BodyHandlers.ofString()).body());
    }

    private void supheliHedefeYonlendir() {
        // localhost -> 127.0.0.1: alan adı değişir ve IP adresli hedef R4 ile şüphelidir
        hedef.createContext("/tuzak", ex -> {
            ex.getResponseHeaders().add("Location", hedefUrl + "/asil");
            ex.sendResponseHeaders(302, -1);
            ex.close();
        });
    }

    @Test
    @Tag("R12")
    void supheliHedefeGidenBaglantiR12Ekler() throws Exception {
        supheliHedefeYonlendir();
        String metin = "bak http://localhost:" + hedef.getAddress().getPort() + "/tuzak";

        JsonNode once = analiz(metin, false);
        JsonNode sonra = analiz(metin, true);

        assertEquals(0, once.get("score").asInt());
        assertTrue(!once.has("destinations"));
        assertEquals(30, sonra.get("score").asInt());
        assertEquals("R12", sonra.get("signals").get(0).get("id").asText());
        assertEquals("127.0.0.1", sonra.get("destinations").get(0).get("finalHost").asText());
    }

    @Test
    @Tag("R12")
    void supheliOlmayanHedefPuaniDegistirmez() throws Exception {
        // 127.0.0.1 -> aynı alan adı: yönlendirme var ama alan adı değişmiyor
        JsonNode j = analiz("bak " + hedefUrl + "/kisa", true);

        assertEquals(25, j.get("score").asInt()); // yalnızca R4 (IP adresli bağlantı)
        assertEquals(1, j.get("destinations").size());
    }

    @Test
    @Tag("R12")
    void baglantiIzlemeliAnalizSinirlidir() throws Exception {
        for (int i = 0; i < 3; i++) analiz("merhaba", true);

        assertTrue(analiz("merhaba", true).has("error"));
        assertTrue(analiz("merhaba", false).has("score"), "Normal analiz sınırdan etkilenmez");
    }
}
