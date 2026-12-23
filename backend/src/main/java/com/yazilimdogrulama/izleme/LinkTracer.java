package com.yazilimdogrulama.izleme;

import com.yazilimdogrulama.izleme.TraceResult.Hop;
import com.yazilimdogrulama.izleme.UrlGuard.UnsafeUrlException;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Bir bağlantının yönlendirme zincirini sunucu tarafında izler. Sayfa içeriği indirilmez veya çalıştırılmaz;
 * yalnızca yanıt durumu ve Location başlığı okunur. İstekte çerez, kimlik bilgisi veya Referer yoktur,
 * bu yüzden kullanıcının hesabı ve cihazı hedef siteye hiç görünmez.
 */
public final class LinkTracer {

    static final int MAX_HOPS = 8;
    private static final Duration HOP_TIMEOUT = Duration.ofSeconds(5);
    private static final long TOTAL_BUDGET_MS = 15_000;
    private static final Set<Integer> REDIRECTS = Set.of(301, 302, 303, 307, 308);
    /** HEAD'i desteklemeyen sunucular için GET ile yeniden denenecek durumlar. */
    private static final Set<Integer> HEAD_REJECTED = Set.of(403, 405, 501);

    private final UrlGuard guard;
    private final HttpClient client;

    public LinkTracer(UrlGuard guard) {
        this.guard = guard;
        // Yönlendirmeleri kendimiz izleriz (her adımda güvenlik denetimi için). Çerez yöneticisi yok.
        this.client = HttpClient.newBuilder()
                .followRedirects(HttpClient.Redirect.NEVER)
                .connectTimeout(HOP_TIMEOUT)
                .build();
    }

    /** İlk adres geçersiz veya güvensizse UnsafeUrlException fırlatır; sonraki adımlardaki sorunlar sonuçta bildirilir. */
    public TraceResult trace(String raw) throws UnsafeUrlException {
        URI current = guard.check(raw);
        long start = System.currentTimeMillis();
        String firstHost = current.getHost();
        List<Hop> hops = new ArrayList<>();
        Set<String> visited = new HashSet<>();
        String outcome = "TAMAM";
        String message = null; // zincir sorunsuz biterse adım sayısına göre yazılır

        while (true) {
            if (!visited.add(current.toString())) {
                outcome = "DONGU";
                message = "Yönlendirme zinciri başa dönüyor (döngü).";
                break;
            }
            if (System.currentTimeMillis() - start > TOTAL_BUDGET_MS) {
                outcome = "ZAMAN_ASIMI";
                message = "İzleme için ayrılan süre doldu.";
                break;
            }
            HttpResponse<?> response;
            try {
                response = fetch(current);
            } catch (HttpTimeoutException e) {
                hops.add(new Hop(current.toString(), current.getHost(), 0));
                outcome = "ZAMAN_ASIMI";
                message = current.getHost() + " zamanında yanıt vermedi.";
                break;
            } catch (IOException e) {
                hops.add(new Hop(current.toString(), current.getHost(), 0));
                outcome = "ULASILAMADI";
                message = current.getHost() + " adresine ulaşılamadı.";
                break;
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                hops.add(new Hop(current.toString(), current.getHost(), 0));
                outcome = "ULASILAMADI";
                message = "İzleme yarıda kesildi.";
                break;
            }
            int status = response.statusCode();
            hops.add(new Hop(current.toString(), current.getHost(), status));

            String location = response.headers().firstValue("Location").orElse(null);
            if (!REDIRECTS.contains(status) || location == null) break;
            if (hops.size() >= MAX_HOPS) {
                outcome = "ADIM_SINIRI";
                message = "Zincir " + MAX_HOPS + " adımdan uzun; izleme burada bırakıldı.";
                break;
            }
            URI next;
            try {
                next = guard.check(current.resolve(location));
            } catch (UnsafeUrlException e) {
                outcome = "GUVENSIZ";
                message = "Zincirin sonraki adımı güvenlik nedeniyle izlenmedi: " + e.getMessage() + ".";
                break;
            } catch (IllegalArgumentException e) {
                outcome = "ULASILAMADI";
                message = "Yönlendirme adresi geçersiz.";
                break;
            }
            current = next;
        }

        Hop last = hops.get(hops.size() - 1);
        if (message == null) {
            int redirects = hops.size() - 1;
            message = redirects == 0
                    ? "Bağlantı yönlendirme olmadan açılıyor."
                    : "Bağlantı " + redirects + " yönlendirmeden sonra son adrese ulaştı.";
        }
        return new TraceResult(List.copyOf(hops), last.url(), last.host(),
                !sameSite(firstHost, last.host()), outcome, message, System.currentTimeMillis() - start);
    }

    /** Önce HEAD (gövde yok); sunucu reddederse gövdesi hiç okunmayan bir GET. */
    private HttpResponse<?> fetch(URI uri) throws IOException, InterruptedException {
        HttpResponse<?> head = client.send(request(uri).method("HEAD", HttpRequest.BodyPublishers.noBody()).build(),
                HttpResponse.BodyHandlers.discarding());
        if (!HEAD_REJECTED.contains(head.statusCode())) return head;
        HttpResponse<java.io.InputStream> get = client.send(request(uri).GET().build(),
                HttpResponse.BodyHandlers.ofInputStream());
        get.body().close(); // gövde okunmadan bağlantı kapatılır
        return get;
    }

    private static HttpRequest.Builder request(URI uri) {
        return HttpRequest.newBuilder(uri)
                .timeout(HOP_TIMEOUT)
                .header("User-Agent", "GuvenliNet-LinkTracer/1.0");
    }

    /** "www." öneki farkı alan adı değişikliği sayılmaz. */
    static boolean sameSite(String a, String b) {
        return strip(a).equalsIgnoreCase(strip(b));
    }

    private static String strip(String host) {
        return host.toLowerCase().startsWith("www.") ? host.substring(4) : host;
    }
}
