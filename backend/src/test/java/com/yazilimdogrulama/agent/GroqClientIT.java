package com.yazilimdogrulama.agent;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Integration test: Groq yerine yerel sahte sunucu; 429 sonrası bekleyip yeniden deneme. */
class GroqClientIT {

    private static final String OK = "{\"choices\":[{\"message\":{\"content\":\"tamam\"}}]}";

    private HttpServer server;
    private final AtomicInteger istek = new AtomicInteger();
    private final List<Long> beklemeler = new ArrayList<>();
    private int sinirliIstekSayisi;
    private int bosYanitSayisi;

    @BeforeEach
    void start() throws Exception {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/chat", ex -> {
            ex.getRequestBody().readAllBytes();
            boolean sinirli = istek.incrementAndGet() <= sinirliIstekSayisi;
            String yanit = istek.get() <= bosYanitSayisi ? "{\"choices\":[]}" : OK;
            byte[] body = (sinirli ? "{\"error\":\"rate limit\"}" : yanit).getBytes(StandardCharsets.UTF_8);
            if (sinirli) ex.getResponseHeaders().add("retry-after", "7");
            ex.sendResponseHeaders(sinirli ? 429 : 200, body.length);
            ex.getResponseBody().write(body);
            ex.close();
        });
        server.start();
    }

    @AfterEach
    void stop() {
        server.stop(0);
    }

    private GroqClient client() {
        URI uri = URI.create("http://127.0.0.1:" + server.getAddress().getPort() + "/chat");
        return new GroqClient("test-anahtari", "test-modeli", uri, beklemeler::add);
    }

    @Test
    void sinirAsilincaBeklerVeTekrarDener() throws Exception {
        sinirliIstekSayisi = 2;

        assertEquals("tamam", client().complete("s", "u"));

        assertEquals(3, istek.get());
        assertEquals(List.of(8000L, 8000L), beklemeler);
    }

    @Test
    void surekliSinirdaSonundaHataVerir() {
        sinirliIstekSayisi = 100;

        IOException e = assertThrows(IOException.class, () -> client().complete("s", "u"));

        assertTrue(e.getMessage().contains("429"));
        assertEquals(GroqClient.MAX_ATTEMPTS, istek.get());
    }

    @Test
    void bosYanitBirKezDahaIstenir() throws Exception {
        bosYanitSayisi = 1;

        assertEquals("tamam", client().complete("s", "u"));
        assertEquals(2, istek.get());
    }

    @Test
    void surekliBosYanittaSonundaHataVerir() {
        bosYanitSayisi = 100;

        IOException e = assertThrows(IOException.class, () -> client().complete("s", "u"));

        assertEquals("LLM bos yanit dondu", e.getMessage());
        assertEquals(GroqClient.ANSWER_ATTEMPTS, istek.get());
    }

    @Test
    void beklemeSuresiSinirlariIcindeKalir() {
        assertEquals(30_000, GroqClient.waitMillis(null));
        assertEquals(30_000, GroqClient.waitMillis("yarin"));
        assertEquals(30_000, GroqClient.waitMillis("-5"));
        assertEquals(1_000, GroqClient.waitMillis("0"));
        assertEquals(14_000, GroqClient.waitMillis("12.4"));
        assertEquals(90_000, GroqClient.waitMillis("3600"));
    }
}
