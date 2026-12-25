package com.yazilimdogrulama;

import static org.junit.jupiter.api.Assertions.assertEquals;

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
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** İzlenebilirlik matrisi çıkarılırken testsiz kaldığı görülen API gereksinimleri. */
class GereksinimKapsamIT {

    private static final HttpClient CLIENT = HttpClient.newHttpClient();
    private static final String BEN = "33333333-3333-3333-3333-333333333333";

    private HttpServer api;
    private HttpServer hedef;

    @AfterEach
    void stop() {
        if (api != null) api.stop(0);
        if (hedef != null) hedef.stop(0);
    }

    private String start(HttpServer server) {
        api = server;
        api.start();
        return "http://localhost:" + api.getAddress().getPort();
    }

    private HttpResponse<String> send(String method, String url, String body) throws Exception {
        return CLIENT.send(HttpRequest.newBuilder(URI.create(url)).header("X-Client-Id", BEN)
                .method(method, body == null ? HttpRequest.BodyPublishers.noBody()
                        : HttpRequest.BodyPublishers.ofString(body)).build(),
                HttpResponse.BodyHandlers.ofString());
    }

    @Tag("G-23")
    @Test
    @DisplayName("Sınır değer: 51 analizden yalnızca en yeni 50'si listelenir")
    void gecmisEnFazla50Kayit() throws Exception {
        String base = start(Main.createServer(0, HistoryRepository.inMemory()));
        for (int i = 1; i <= 51; i++) send("POST", base + "/analyze", "{\"text\":\"mesaj " + i + "\"}");

        JsonNode liste = new ObjectMapper().readTree(send("GET", base + "/history", null).body());

        assertEquals(50, liste.size());
        assertEquals("mesaj 51", liste.get(0).get("summary").asText());
        assertEquals("mesaj 2", liste.get(49).get("summary").asText());
    }

    @Tag("G-25")
    @Tag("G-26")
    @ParameterizedTest
    @CsvSource({"GET, /history/1, 405", "POST, /history/csv, 405", "GET, /history/yok, 404"})
    void gecmisAltYollari(String method, String path, int status) throws Exception {
        String base = start(Main.createServer(0, HistoryRepository.inMemory()));

        assertEquals(status, send(method, base + path, null).statusCode());
    }

    @Tag("G-12")
    @Tag("G-36")
    @ParameterizedTest
    @CsvSource({"/analyze, 120", "/trace, 10"})
    @DisplayName("Sınır değer: varsayılan sunucuda izin verilen son istek geçer, bir sonraki 429 alır")
    void varsayilanIstekSinirlari(String path, int limit) throws Exception {
        String url = start(Main.createServer(0, HistoryRepository.inMemory())) + path;
        // Boş gövde 400 döner ama sınıra sayılır; ağ erişimi ve kayıt olmaz.
        for (int i = 1; i <= limit; i++) assertEquals(400, send("POST", url, "{}").statusCode(), "istek " + i);

        assertEquals(429, send("POST", url, "{}").statusCode());
    }

    @Tag("R12")
    @Tag("G-21")
    @Test
    @DisplayName("En fazla 3 bağlantı izlenir, R12 bir kez eklenir ve izlemeli analiz geçmişe yazılmaz")
    void baglantiIzlemeliAnalizinSinirlari() throws Exception {
        hedef = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        int port = hedef.getAddress().getPort();
        hedef.createContext("/tuzak", ex -> {
            ex.getResponseHeaders().add("Location", "http://127.0.0.1:" + port + "/son");
            ex.sendResponseHeaders(302, -1);
            ex.close();
        });
        hedef.createContext("/son", ex -> {
            ex.sendResponseHeaders(200, -1);
            ex.close();
        });
        hedef.start();
        String base = start(Main.createServer(0, HistoryRepository.inMemory(),
                new LinkTracer(UrlGuard.permissiveForTests()), new RateLimiter(10, 60_000)));
        String link = "http://localhost:" + port + "/tuzak?n=";

        JsonNode r = new ObjectMapper().readTree(send("POST", base + "/analyze",
                "{\"text\":\"" + link + "1 " + link + "2 " + link + "3 " + link + "4\",\"followLinks\":true}").body());

        assertEquals(3, r.get("destinations").size());
        assertEquals(30, r.get("score").asInt());
        assertEquals(1, r.get("signals").size());
        assertEquals("[]", send("GET", base + "/history", null).body());
    }

    @Tag("G-15")
    @Test
    @DisplayName("followLinks verilmezse bağlantıya hiç istek gitmez ve aynı metin aynı yanıtı verir")
    void followLinksYoksaBaglantiAcilmaz() throws Exception {
        var istek = new java.util.concurrent.atomic.AtomicInteger();
        hedef = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        hedef.createContext("/x", ex -> {
            istek.incrementAndGet();
            ex.sendResponseHeaders(200, -1);
            ex.close();
        });
        hedef.start();
        String base = start(Main.createServer(0, HistoryRepository.inMemory(),
                new LinkTracer(UrlGuard.permissiveForTests()), new RateLimiter(10, 60_000)));
        String govde = "{\"text\":\"hemen http://127.0.0.1:" + hedef.getAddress().getPort() + "/x\"}";

        String ilk = send("POST", base + "/analyze", govde).body();

        assertEquals(ilk, send("POST", base + "/analyze", govde).body());
        assertEquals(0, istek.get());
    }
}
