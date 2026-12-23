package com.yazilimdogrulama.izleme;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpServer;
import com.yazilimdogrulama.izleme.UrlGuard.UnsafeUrlException;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Integration test: gerçek HTTP sunucusuna karşı yönlendirme zinciri izleme. */
class LinkTracerIT {

    private HttpServer server;
    private String base;
    private final LinkTracer tracer = new LinkTracer(UrlGuard.permissiveForTests());
    private final AtomicReference<Headers> sonIstekBasliklari = new AtomicReference<>();

    private void yonlendir(String yol, int durum, String hedef) {
        server.createContext(yol, ex -> {
            sonIstekBasliklari.set(ex.getRequestHeaders());
            ex.getResponseHeaders().add("Location", hedef);
            ex.sendResponseHeaders(durum, -1);
            ex.close();
        });
    }

    private void yanitla(String yol, int durum) {
        server.createContext(yol, ex -> {
            sonIstekBasliklari.set(ex.getRequestHeaders());
            ex.sendResponseHeaders(durum, -1);
            ex.close();
        });
    }

    @BeforeEach
    void start() throws Exception {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.start();
        base = "http://127.0.0.1:" + server.getAddress().getPort();
    }

    @AfterEach
    void stop() {
        server.stop(0);
    }

    @Test
    void yonlendirmesizBaglantiTekAdimdirVeTamamDoner() throws Exception {
        yanitla("/duz", 200);

        TraceResult r = tracer.trace(base + "/duz");

        assertEquals(1, r.hops().size());
        assertEquals(200, r.hops().get(0).status());
        assertEquals("TAMAM", r.outcome());
        assertEquals("Bağlantı yönlendirme olmadan açılıyor.", r.message());
        assertEquals(base + "/duz", r.finalUrl());
        assertFalse(r.hostChanged());
    }

    @Test
    void yonlendirmeZinciriAdimAdimIzlenir() throws Exception {
        yonlendir("/a", 301, "/b");
        yonlendir("/b", 302, base + "/c");
        yanitla("/c", 200);

        TraceResult r = tracer.trace(base + "/a");

        assertEquals(3, r.hops().size());
        assertEquals(301, r.hops().get(0).status());
        assertEquals(302, r.hops().get(1).status());
        assertEquals(200, r.hops().get(2).status());
        assertEquals(base + "/c", r.finalUrl());
        assertEquals("Bağlantı 2 yönlendirmeden sonra son adrese ulaştı.", r.message());
        assertEquals("TAMAM", r.outcome());
    }

    @Test
    void goreliLocationBasligiCozulur() throws Exception {
        yonlendir("/x", 307, "/y");
        yanitla("/y", 200);

        assertEquals(base + "/y", tracer.trace(base + "/x").finalUrl());
    }

    @Test
    void sonAlanAdiFarkliysaHostChangedTrueDoner() throws Exception {
        int port = server.getAddress().getPort();
        yonlendir("/git", 302, "http://localhost:" + port + "/vardi");
        yanitla("/vardi", 200);

        TraceResult r = tracer.trace(base + "/git");

        assertTrue(r.hostChanged());
        assertEquals("127.0.0.1", r.hops().get(0).host());
        assertEquals("localhost", r.finalHost());
    }

    @Test
    void headReddedilirseGetIleDenenir() throws Exception {
        server.createContext("/head-yok", ex -> {
            if ("HEAD".equals(ex.getRequestMethod())) {
                ex.sendResponseHeaders(405, -1);
            } else {
                ex.getResponseHeaders().add("Location", "/hedef");
                ex.sendResponseHeaders(302, -1);
            }
            ex.close();
        });
        yanitla("/hedef", 200);

        TraceResult r = tracer.trace(base + "/head-yok");

        assertEquals(base + "/hedef", r.finalUrl());
        assertEquals(2, r.hops().size());
    }

    @Test
    void donguTespitEdilir() throws Exception {
        yonlendir("/l1", 302, "/l2");
        yonlendir("/l2", 302, "/l1");

        TraceResult r = tracer.trace(base + "/l1");

        assertEquals("DONGU", r.outcome());
        assertEquals(2, r.hops().size());
    }

    @Test
    void uzunZincirAdimSiniirindaKesilir() throws Exception {
        server.createContext("/n", ex -> {
            int i = Integer.parseInt(ex.getRequestURI().getPath().substring("/n/".length()));
            ex.getResponseHeaders().add("Location", "/n/" + (i + 1));
            ex.sendResponseHeaders(302, -1);
            ex.close();
        });

        TraceResult r = tracer.trace(base + "/n/0");

        assertEquals("ADIM_SINIRI", r.outcome());
        assertEquals(LinkTracer.MAX_HOPS, r.hops().size());
    }

    @Test
    void locationOlmayanYonlendirmeOradaBiter() throws Exception {
        yanitla("/bos", 302);

        TraceResult r = tracer.trace(base + "/bos");

        assertEquals("TAMAM", r.outcome());
        assertEquals(1, r.hops().size());
    }

    @Test
    void sunucuHatasiAdimdaGorunurVeZincirBiter() throws Exception {
        yanitla("/hata", 500);

        TraceResult r = tracer.trace(base + "/hata");

        assertEquals(500, r.hops().get(0).status());
        assertEquals("TAMAM", r.outcome());
    }

    @Test
    void yonlendirmeGuvensizSemayaGidiyorsaDurdurulur() throws Exception {
        yonlendir("/k", 302, "file:///etc/passwd");

        TraceResult r = tracer.trace(base + "/k");

        assertEquals("GUVENSIZ", r.outcome());
        assertEquals(1, r.hops().size());
        assertEquals(base + "/k", r.finalUrl());
    }

    @Test
    void ulasilamayanAdresULASILAMADIDoner() throws Exception {
        int kapaliPort;
        try (ServerSocket s = new ServerSocket(0)) {
            kapaliPort = s.getLocalPort();
        }

        TraceResult r = tracer.trace("http://127.0.0.1:" + kapaliPort + "/");

        assertEquals("ULASILAMADI", r.outcome());
        assertEquals(0, r.hops().get(0).status());
    }

    @Test
    void istekteCerezVeRefererYoktur() throws Exception {
        yanitla("/gizli", 200);

        tracer.trace(base + "/gizli");

        Headers h = sonIstekBasliklari.get();
        assertNull(h.getFirst("Cookie"));
        assertNull(h.getFirst("Referer"));
        assertNull(h.getFirst("Authorization"));
        assertEquals("GuvenliNet-LinkTracer/1.0", h.getFirst("User-Agent"));
    }

    @Test
    void ilkAdresGecersizseIstisnaFirlatir() {
        assertThrows(UnsafeUrlException.class, () -> tracer.trace("ftp://ornek.com/x"));
        assertThrows(UnsafeUrlException.class, () -> new LinkTracer(UrlGuard.strict()).trace("http://127.0.0.1/"));
    }

    @Test
    void wwwFarkiAlanAdiDegisikligiSayilmaz() {
        assertTrue(LinkTracer.sameSite("paypal.com", "www.paypal.com"));
        assertFalse(LinkTracer.sameSite("paypal.com", "paypal-giris.xyz"));
    }
}
