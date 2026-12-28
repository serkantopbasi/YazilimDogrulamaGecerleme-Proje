package com.yazilimdogrulama.e2e;

import com.sun.net.httpserver.HttpServer;
import com.yazilimdogrulama.Main;
import com.yazilimdogrulama.aciklama.Explainer;
import com.yazilimdogrulama.gecmis.HistoryRepository;
import com.yazilimdogrulama.izleme.LinkTracer;
import com.yazilimdogrulama.izleme.RateLimiter;
import com.yazilimdogrulama.izleme.UrlGuard;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Path;
import java.time.Duration;

/**
 * E2E test ortamı: backend'i (varsayılan 8080) bu süreçte başlatır, frontend'i ise
 * zaten çalışıyorsa kullanır, çalışmıyorsa "npm run start" ile başlatır.
 * Not: frontend'in önceden "npm run build" ile derlenmiş olması gerekir.
 */
final class TestOrtami {

    static final String FRONTEND_URL = System.getenv().getOrDefault("FRONTEND_URL", "http://localhost:3000");
    /**
     * Frontend bu porta istek atacak şekilde derlenmiş olmalı. 8080 doluysa:
     * NEXT_PUBLIC_API_URL=http://localhost:18080 npm run build; E2E_BACKEND_PORT=18080 mvn verify -Pe2e
     */
    static final int BACKEND_PORT = Integer.parseInt(System.getenv().getOrDefault("E2E_BACKEND_PORT", "8080"));

    /** E2E gerçek LLM'e gitmez; açıklama isteğine bu sabit yanıt döner. */
    static final String ACIKLAMA = "Bu mesaj sizi acele ettiriyor.";

    private HttpServer backend;
    /** Bağlantı izleme senaryoları için yerel sahte hedef: /kisa -> /asil (alan adı değişir: 127.0.0.1 -> localhost). */
    private HttpServer hedef;
    private Process frontendSureci;

    void baslat() throws Exception {
        hedef = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        int hedefPort = hedef.getAddress().getPort();
        hedef.createContext("/kisa", ex -> {
            ex.getResponseHeaders().add("Location", "http://localhost:" + hedefPort + "/asil");
            ex.sendResponseHeaders(302, -1);
            ex.close();
        });
        hedef.createContext("/asil", ex -> {
            ex.sendResponseHeaders(200, -1);
            ex.close();
        });
        hedef.start();
        // Yerel sahte hedefe izin vermek için yalnızca testte gevşek koruma kullanılır; canlıda UrlGuard.strict() var.
        backend = Main.createServer(BACKEND_PORT, HistoryRepository.inMemory(),
                new LinkTracer(UrlGuard.permissiveForTests()), new RateLimiter(1000, 60_000), new RateLimiter(10_000, 60_000),
                new Explainer((system, user) -> ACIKLAMA), null);
        backend.start();
        if (!erisilebilir(FRONTEND_URL)) {
            frontendSureci = new ProcessBuilder("npm", "run", "start")
                    .directory(Path.of("..", "frontend").toFile())
                    .redirectErrorStream(true)
                    .redirectOutput(ProcessBuilder.Redirect.DISCARD)
                    .start();
            bekle(FRONTEND_URL, Duration.ofSeconds(90));
        }
    }

    /** İzleme senaryolarının hedefi: bu adres bir kez yönlendirir (302) ve alan adını değiştirir. */
    String yonlendirenAdres() {
        return "http://127.0.0.1:" + hedef.getAddress().getPort() + "/kisa";
    }

    /** Backend'i durdurur (sunucuya ulaşılamama senaryosu için). */
    void backendiDurdur() {
        if (backend != null) {
            backend.stop(0);
            backend = null;
        }
    }

    void durdur() {
        backendiDurdur();
        if (hedef != null) hedef.stop(0);
        if (frontendSureci != null) {
            frontendSureci.descendants().forEach(ProcessHandle::destroy);
            frontendSureci.destroy();
        }
    }

    private static boolean erisilebilir(String url) {
        try {
            // HTTP/1.1 zorunlu: Java'nın varsayılan HTTP/2 yükseltmesi Next.js'te yanıtsız kalıyor.
            HttpResponse<Void> r = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1).build().send(
                    HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(3)).build(),
                    HttpResponse.BodyHandlers.discarding());
            return r.statusCode() < 500;
        } catch (IOException | InterruptedException e) {
            return false;
        }
    }

    private static void bekle(String url, Duration sure) throws InterruptedException {
        long bitis = System.nanoTime() + sure.toNanos();
        while (System.nanoTime() < bitis) {
            if (erisilebilir(url)) return;
            Thread.sleep(1000);
        }
        throw new IllegalStateException("Frontend ayaga kalkmadi: " + url
                + " (once 'npm run build' calistirdiniz mi?)");
    }
}
