package com.yazilimdogrulama;

import org.junit.jupiter.api.Tag;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpServer;
import com.yazilimdogrulama.gecmis.HistoryEntry;
import com.yazilimdogrulama.gecmis.HistoryRepository;
import com.yazilimdogrulama.izleme.LinkTracer;
import com.yazilimdogrulama.izleme.RateLimiter;
import com.yazilimdogrulama.izleme.UrlGuard;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

/** Integration test: API'nin reddetmesi gereken girdiler ve hata yanıtları. */
class GirdiKosullariIT {

    private static final HttpClient CLIENT = HttpClient.newHttpClient();
    private HttpServer server;

    private String start(HistoryRepository history, int analyzeLimit) throws Exception {
        server = Main.createServer(0, history, new LinkTracer(UrlGuard.strict()), new RateLimiter(10, 60_000),
                new RateLimiter(analyzeLimit, 60_000));
        server.start();
        return "http://localhost:" + server.getAddress().getPort();
    }

    private String start() throws Exception {
        return start(HistoryRepository.inMemory(), 100);
    }

    @AfterEach
    void stop() {
        server.stop(0);
    }

    private HttpResponse<String> post(String url, String body) throws Exception {
        return CLIENT.send(HttpRequest.newBuilder(URI.create(url)).POST(HttpRequest.BodyPublishers.ofString(body)).build(),
                HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> get(String url) throws Exception {
        return CLIENT.send(HttpRequest.newBuilder(URI.create(url)).header("X-Client-Id",
                "00000000-0000-4000-8000-000000000001").build(), HttpResponse.BodyHandlers.ofString());
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "/analyze|{\"text\":123}",
            "/analyze|{\"text\":{\"a\":1}}",
            "/analyze|{\"text\":[\"a\"]}",
            "/analyze|{\"text\":\"a\",\"followLinks\":\"true\"}",
            "/analyze|[]",
            "/analyze|null",
            "/trace|{\"url\":123}",
    })
    @DisplayName("Yanlış tipte alan 400 döner")
    @Tag("G-10")
    void yanlisTip400(String path, String body) throws Exception {
        HttpResponse<String> res = post(start() + path, body);
        assertEquals(400, res.statusCode());
        assertTrue(new ObjectMapper().readTree(res.body()).hasNonNull("error"));
    }

    @Test
    @DisplayName("5001 karakterlik metin 400 döner")
    @Tag("G-06")
    void uzunMetin400() throws Exception {
        assertEquals(400, post(start() + "/analyze", "{\"text\":\"" + "a".repeat(5001) + "\"}").statusCode());
    }

    @ParameterizedTest
    @CsvSource({"/analyze, 65536", "/analyze, 5000000", "/trace, 65536"})
    @DisplayName("64 KB'tan büyük gövde 413 döner ve sunucu çalışmaya devam eder")
    @Tag("G-09")
    void buyukGovde413(String path, int size) throws Exception {
        String base = start();
        assertEquals(413, post(base + path, "{\"text\":\"" + "a".repeat(size) + "\"}").statusCode());
        assertEquals(200, get(base + "/health").statusCode());
    }

    @ParameterizedTest
    @ValueSource(strings = {"/healthxyz", "/health/x", "/analyzeXYZ", "/analyze/", "/tracex"})
    @DisplayName("Tanımsız adres 404 döner")
    @Tag("G-11")
    void tanimsizAdres404(String path) throws Exception {
        assertEquals(404, post(start() + path, "{\"text\":\"a\"}").statusCode());
    }

    @Test
    @DisplayName("Analiz istek sınırı aşılınca 429 döner")
    @Tag("G-12")
    void analizSiniri429() throws Exception {
        String base = start(HistoryRepository.inMemory(), 2);
        assertEquals(200, post(base + "/analyze", "{\"text\":\"a\"}").statusCode());
        assertEquals(200, post(base + "/analyze", "{\"text\":\"a\"}").statusCode());
        assertEquals(429, post(base + "/analyze", "{\"text\":\"a\"}").statusCode());
    }

    @Test
    @DisplayName("Regresyon: vekil adresi her istekte değişse de sınır CF-Connecting-IP'ye göre işler")
    @Tag("G-12")
    void sinirGercekIstemciyeGoreIsler() throws Exception {
        String url = start(HistoryRepository.inMemory(), 1) + "/analyze";

        assertEquals(200, postFrom(url, "203.0.113.7", "10.0.0.1"));
        assertEquals(429, postFrom(url, "203.0.113.7", "10.0.0.2"));
        assertEquals(200, postFrom(url, "203.0.113.8", "10.0.0.2"));
    }

    private int postFrom(String url, String client, String proxy) throws Exception {
        return CLIENT.send(HttpRequest.newBuilder(URI.create(url)).header("CF-Connecting-IP", client)
                .header("X-Forwarded-For", client + ", " + proxy)
                .POST(HttpRequest.BodyPublishers.ofString("{\"text\":\"a\"}")).build(),
                HttpResponse.BodyHandlers.discarding()).statusCode();
    }

    @Test
    @DisplayName("Veritabanı hata verirse istek yanıtsız kalmaz, 500 döner")
    @Tag("G-13")
    void beklenmeyenHata500() throws Exception {
        HistoryRepository broken = new HistoryRepository("jdbc:h2:mem:bozuk;DB_CLOSE_DELAY=-1") {
            @Override
            public List<HistoryEntry> latest(String clientId, int limit) {
                throw new IllegalStateException("veritabani yok");
            }
        };
        HttpResponse<String> res = get(start(broken, 100) + "/history");
        assertEquals(500, res.statusCode());
        assertTrue(!res.body().contains("veritabani"), "ic hata ayrintisi istemciye gitmemeli");
    }
}
