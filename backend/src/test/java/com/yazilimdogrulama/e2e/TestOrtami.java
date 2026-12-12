package com.yazilimdogrulama.e2e;

import com.sun.net.httpserver.HttpServer;
import com.yazilimdogrulama.Main;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Path;
import java.time.Duration;

/**
 * E2E test ortamı: backend'i (8080) bu süreçte başlatır, frontend'i ise
 * zaten çalışıyorsa kullanır, çalışmıyorsa "npm run start" ile başlatır.
 * Not: frontend'in önceden "npm run build" ile derlenmiş olması gerekir.
 */
final class TestOrtami {

    static final String FRONTEND_URL = System.getenv().getOrDefault("FRONTEND_URL", "http://localhost:3000");
    static final int BACKEND_PORT = 8080; // frontend bu adrese istek atacak şekilde derlenir

    private HttpServer backend;
    private Process frontendSureci;

    void baslat() throws Exception {
        backend = Main.createServer(BACKEND_PORT);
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

    /** Backend'i durdurur (sunucuya ulaşılamama senaryosu için). */
    void backendiDurdur() {
        if (backend != null) {
            backend.stop(0);
            backend = null;
        }
    }

    void durdur() {
        backendiDurdur();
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
