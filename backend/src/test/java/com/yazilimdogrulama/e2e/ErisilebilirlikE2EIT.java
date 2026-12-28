package com.yazilimdogrulama.e2e;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.deque.html.axecore.results.Rule;
import com.deque.html.axecore.selenium.AxeBuilder;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.openqa.selenium.WebDriver;

/** axe-core ile erişilebilirlik (WCAG) denetimi ve güvenlik başlıkları. Rapor: target/erisilebilirlik-raporu.md */
@Tag("e2e")
class ErisilebilirlikE2EIT {

    private static final TestOrtami ORTAM = new TestOrtami();
    private static final Path RAPOR = Path.of("target", "erisilebilirlik-raporu.md");
    private static final Set<String> ENGEL = Set.of("serious", "critical");

    private WebDriver driver;

    @BeforeAll
    static void ortamiBaslat() throws Exception {
        ORTAM.baslat();
        String tabloBasligi = "| Sayfa | Kural | Önem | Öğe sayısı |\n|---|---|---|---|\n";
        Files.writeString(RAPOR, "# Erişilebilirlik raporu (axe-core)\n\n" + tabloBasligi);
    }

    @AfterAll
    static void ortamiDurdur() {
        ORTAM.durdur();
    }

    @BeforeEach
    void tarayiciyiAc() {
        driver = Tarayici.ac(true);
    }

    @AfterEach
    void tarayiciyiKapat() {
        if (driver != null) driver.quit();
    }

    /** Bulguların tamamını rapora yazar; ciddi ve kritik olanları döner. */
    private List<String> ciddiIhlaller(String sayfa) throws IOException {
        List<Rule> ihlaller = new AxeBuilder().analyze(driver).getViolations();
        StringBuilder satirlar = new StringBuilder();
        for (Rule r : ihlaller) {
            satirlar.append("| ").append(sayfa).append(" | ").append(r.getId()).append(" | ").append(r.getImpact())
                    .append(" | ").append(r.getNodes().size()).append(" |\n");
        }
        if (ihlaller.isEmpty()) satirlar.append("| ").append(sayfa).append(" | - | - | 0 |\n");
        Files.writeString(RAPOR, satirlar, StandardOpenOption.APPEND);
        return ihlaller.stream().filter(r -> ENGEL.contains(r.getImpact()))
                .map(r -> r.getId() + ": " + r.getNodes().stream().limit(4)
                        .map(n -> n.getTarget() + " " + n.getFailureSummary()).toList())
                .toList();
    }

    @Tag("G-43")
    @ParameterizedTest
    @ValueSource(strings = {"/", "/analiz", "/gecmis", "/istatistik", "/nasil-calisir",
            "/rehber", "/test", "/proje", "/olmayan-sayfa"})
    @DisplayName("Sayfada ciddi veya kritik erişilebilirlik ihlali yoktur")
    void sayfadaCiddiIhlalYok(String yol) throws IOException {
        driver.get(TestOrtami.FRONTEND_URL + yol);
        new org.openqa.selenium.support.ui.WebDriverWait(driver, java.time.Duration.ofSeconds(10))
                .until(d -> !d.findElements(org.openqa.selenium.By.tagName("h1")).isEmpty());

        assertEquals(List.of(), ciddiIhlaller(yol));
    }

    @Tag("G-43")
    @Test
    @DisplayName("Analiz sonucu ve dolu geçmiş görünümünde de ciddi ihlal yoktur")
    void sonucVeGecmisteCiddiIhlalYok() throws IOException {
        AnalizSayfasi analiz = new AnalizSayfasi(driver).ac();
        analiz.ornekSec("kargo").analizEt();
        analiz.puan();
        assertEquals(List.of(), ciddiIhlaller("/analiz (sonuç)"));

        new GecmisSayfasi(driver).ac().yuklenmeyiBekle();
        assertEquals(List.of(), ciddiIhlaller("/gecmis (kayıtlı)"));
    }

    @Tag("G-43")
    @ParameterizedTest
    @ValueSource(strings = {"okyanus", "gunbatimi", "orman", "menekse"})
    @DisplayName("Diğer renk temalarında da ciddi ihlal yoktur")
    void temalardaCiddiIhlalYok(String tema) throws IOException {
        AnalizSayfasi analiz = new AnalizSayfasi(driver).ac();
        analiz.temaSec(tema);
        analiz.ornekSec("kargo").analizEt();
        analiz.puan();

        assertEquals(List.of(), ciddiIhlaller("/analiz (" + tema + ")"));
    }

    @Tag("G-44")
    @Test
    @DisplayName("Arayüz temel güvenlik başlıklarını gönderir")
    void guvenlikBasliklari() throws Exception {
        var yanit = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1).build().send(
                HttpRequest.newBuilder(URI.create(TestOrtami.FRONTEND_URL + "/analiz")).build(),
                HttpResponse.BodyHandlers.discarding());

        assertEquals("nosniff", yanit.headers().firstValue("X-Content-Type-Options").orElse(""));
        assertEquals("DENY", yanit.headers().firstValue("X-Frame-Options").orElse(""));
        assertEquals("strict-origin-when-cross-origin", yanit.headers().firstValue("Referrer-Policy").orElse(""));
        assertEquals("", yanit.headers().firstValue("X-Powered-By").orElse(""));
    }
}
