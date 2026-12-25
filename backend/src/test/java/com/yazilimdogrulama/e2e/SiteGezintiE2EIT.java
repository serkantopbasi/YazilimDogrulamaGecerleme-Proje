package com.yazilimdogrulama.e2e;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * Çok sayfalı site testleri: menü, alt bilgi, her sayfanın içeriği, 404 ve analiz geçmişi.
 * Çalıştırma: mvn verify -Pe2e   (önce frontend'i derleyin: cd frontend && npm run build)
 */
@Tag("e2e")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class SiteGezintiE2EIT {

    private static final TestOrtami ORTAM = new TestOrtami();
    private static final List<String> MENU =
            List.of("Ana sayfa", "Analiz", "Geçmiş", "Nasıl çalışır", "Rehber", "Test et", "Proje");

    private static final String ANA_BASLIK = "Dolandırıcılık mesajlarını saniyeler içinde tanı";

    private WebDriver driver;

    @BeforeAll
    static void ortamiBaslat() throws Exception {
        ORTAM.baslat();
    }

    @AfterAll
    static void ortamiDurdur() {
        ORTAM.durdur();
    }

    @BeforeEach
    void tarayiciyiAc() {
        ChromeOptions secenekler = new ChromeOptions();
        secenekler.addArguments("--headless=new", "--no-sandbox", "--disable-gpu", "--window-size=1280,900");
        driver = new ChromeDriver(secenekler);
    }

    @AfterEach
    void tarayiciyiKapat() {
        if (driver != null) driver.quit();
    }

    private void baslikBekle(String beklenen) {
        new WebDriverWait(driver, java.time.Duration.ofSeconds(10)).until(
                ExpectedConditions.textToBe(org.openqa.selenium.By.tagName("h1"), beklenen));
    }

    @Test
    @Order(1)
    @DisplayName("Menü ve alt bilgi her sayfada görünür; aktif öğe açık sayfayı gösterir")
    @Tag("G-40")
    void menuVeAltBilgiHerSayfadaGorunur() {
        menuVeAltBilgiDogrula(new AnaSayfasi(driver).ac(), "Ana sayfa");
        menuVeAltBilgiDogrula(new AnalizSayfasi(driver).ac(), "Analiz");
        menuVeAltBilgiDogrula(new GecmisSayfasi(driver).ac(), "Geçmiş");
        menuVeAltBilgiDogrula(new NasilCalisirSayfasi(driver).ac(), "Nasıl çalışır");
        menuVeAltBilgiDogrula(new RehberSayfasi(driver).ac(), "Rehber");
        menuVeAltBilgiDogrula(new TestSayfasi(driver).ac(), "Test et");
        menuVeAltBilgiDogrula(new ProjeSayfasi(driver).ac(), "Proje");
    }

    private static void menuVeAltBilgiDogrula(SiteSayfasi sayfa, String aktif) {
        assertEquals(MENU, sayfa.menuOgeleri());
        assertEquals(aktif, sayfa.aktifMenuOgesi());
        assertTrue(sayfa.altBilgiGorunuyor(), "Alt bilgi " + aktif + " sayfasında görünmeli");
    }

    @Test
    @Order(2)
    @DisplayName("Menüden tıklayarak tüm sayfalar gezilebilir")
    @Tag("G-40")
    void menuyleSayfalarArasindaGezilir() {
        AnalizSayfasi analiz = new AnalizSayfasi(driver).ac();

        analiz.menudenGit("gecmis");
        baslikBekle("Analiz geçmişi");
        analiz.menudenGit("anasayfa");
        baslikBekle(ANA_BASLIK);
        analiz.menudenGit("nasil-calisir");
        baslikBekle("Nasıl çalışır");
        analiz.menudenGit("rehber");
        baslikBekle("Dolandırıcılık rehberi");
        analiz.menudenGit("test");
        baslikBekle("Bu mesaj dolandırıcılık mı?");
        analiz.menudenGit("proje");
        baslikBekle("Proje ve pipeline");
        analiz.menudenGit("analiz");
        baslikBekle("Tehdit analiz konsolu");
    }

    @Test
    @Order(3)
    @DisplayName("Marka (logo) bağlantısı ana sayfaya götürür")
    @Tag("G-40")
    void markaAnaSayfayaGoturur() {
        ProjeSayfasi proje = new ProjeSayfasi(driver).ac();

        proje.markayaTikla();

        baslikBekle(ANA_BASLIK);
    }

    @Test
    @Order(16)
    @DisplayName("Ana sayfa: başlık, örnek sonuç önizlemesi, 3 adım, 6 özellik ve 11 işaret görünür")
    @Tag("G-40")
    void anaSayfaTanitimiGosterir() {
        AnaSayfasi ana = new AnaSayfasi(driver).ac();

        assertEquals(ANA_BASLIK, ana.baslik());
        assertTrue(ana.onizlemeGorunuyor());
        assertEquals(List.of("Yapıştır", "Analiz et", "Sonucu oku"), ana.adimBasliklari());
        assertEquals(6, ana.ozellikKartiSayisi());
        assertEquals(11, ana.tanidigiIsaretSayisi());
    }

    @Test
    @Order(17)
    @DisplayName("Ana sayfadaki iki çağrı düğmesi de analiz sayfasına götürür")
    @Tag("G-40")
    void anaSayfaCagrilariAnalizeGoturur() {
        AnaSayfasi ana = new AnaSayfasi(driver).ac();
        ana.analizeGit();
        baslikBekle("Tehdit analiz konsolu");
        assertTrue(ana.adres().endsWith("/analiz"));

        ana.ac().altCagridanAnalizeGit();
        baslikBekle("Tehdit analiz konsolu");
    }

    @Test
    @Order(4)
    @DisplayName("Nasıl çalışır: R1-R11 kuralları puanlarıyla ve 3 risk seviyesi listelenir")
    @Tag("G-41")
    void nasilCalisirKurallariListeler() {
        NasilCalisirSayfasi sayfa = new NasilCalisirSayfasi(driver).ac();

        assertEquals("Nasıl çalışır", sayfa.baslik());
        assertEquals(List.of("R1", "R2", "R3", "R4", "R5", "R6", "R7", "R8", "R9", "R10", "R11"), sayfa.kuralKimlikleri());
        assertEquals(List.of("+30", "+35", "+15", "+25", "+30", "+20", "+25", "+25", "+30", "+30", "+20"),
                sayfa.kuralPuanlari());
        assertEquals(3, sayfa.seviyeKartiSayisi());
    }

    @Test
    @Order(5)
    @DisplayName("Proje: CI/CD akışı Commit'ten Deploy'a 7 adımı sırayla gösterir")
    @Tag("G-41")
    void projeSayfasiPipelineGosterir() {
        ProjeSayfasi sayfa = new ProjeSayfasi(driver).ac();

        assertEquals("Proje ve pipeline", sayfa.baslik());
        assertEquals(List.of("Commit", "Unit Test", "Integration Test", "Frontend Build", "E2E Test", "AI Agent", "Deploy"),
                sayfa.adimlar());
    }

    @Test
    @Order(6)
    @DisplayName("Var olmayan adres: 404 sayfası görünür ve ana sayfaya dönülebilir")
    @Tag("G-40")
    void olmayanAdres404Gosterir() {
        BulunamadiSayfasi sayfa = new BulunamadiSayfasi(driver, "/olmayan-sayfa").ac();

        assertEquals("404", sayfa.kod());
        assertEquals("Sayfa bulunamadı", sayfa.baslik());
        assertEquals(MENU, sayfa.menuOgeleri(), "404 sayfasında da menü olmalı");

        sayfa.anaSayfayaDon();
        baslikBekle(ANA_BASLIK);
    }

    @Test
    @Order(7)
    @DisplayName("Geçmiş temizlenince boş durum mesajı görünür")
    void gecmisTemizlenincebosGorunur() {
        GecmisSayfasi gecmis = new GecmisSayfasi(driver).ac();

        gecmis.temizle();

        assertTrue(gecmis.bosDurumGorunuyor());
        assertEquals(0, gecmis.kayitSayisi());
    }

    @Test
    @Order(8)
    @DisplayName("Analiz yapılınca Geçmiş sayfasında özet, puan ve seviye görünür; temizleyince silinir")
    @Tag("G-21")
    void analizGecmiseDuser() {
        (new GecmisSayfasi(driver).ac()).temizle();

        AnalizSayfasi analiz = new AnalizSayfasi(driver).ac();
        analiz.mesajYaz("hemen").analizEt();
        assertEquals("15/100", analiz.puan());
        analiz.menudenGit("gecmis");
        baslikBekle("Analiz geçmişi");

        GecmisSayfasi gecmis = new GecmisSayfasi(driver);
        assertEquals(List.of("hemen"), gecmis.ozetler());
        assertEquals(List.of("15/100"), gecmis.puanlar());
        assertEquals(List.of("Düşük risk"), gecmis.seviyeler());

        gecmis.temizle();
        assertTrue(gecmis.bosDurumGorunuyor());
    }

    @Test
    @Order(9)
    @DisplayName("Tema seçilince uygulanır ve sayfa yenilenip başka sayfaya geçilince korunur")
    @Tag("G-40")
    void temaSecimiKorunur() {
        AnalizSayfasi analiz = new AnalizSayfasi(driver).ac();
        analiz.temaSec("orman");
        new WebDriverWait(driver, java.time.Duration.ofSeconds(5)).until(d -> "orman".equals(analiz.aktifTema()));

        driver.navigate().refresh();
        GecmisSayfasi gecmis = new GecmisSayfasi(driver).ac();

        assertEquals("orman", gecmis.aktifTema());
    }

    @Test
    @Order(10)
    @DisplayName("Geçmiş sayfası özet kutularını gösterir: toplam, ortalama ve yüksek riskli sayısı")
    void gecmisOzetKutulariniGosterir() {
        GecmisSayfasi gecmis = new GecmisSayfasi(driver).ac().temizle();
        assertEquals("0", gecmis.ozet("stat-total"));
        assertEquals("0/100", gecmis.ozet("stat-average"));

        AnalizSayfasi analiz = new AnalizSayfasi(driver).ac();
        analiz.mesajYaz("hemen").analizEt();
        analiz.puan();
        analiz.mesajYaz("Hemen tıklayın: bit.ly/abc123").analizEt();
        assertEquals("60/100", analiz.puan());
        analiz.menudenGit("gecmis");
        baslikBekle("Analiz geçmişi");

        assertEquals("2", gecmis.ozet("stat-total"));
        assertEquals("38/100", gecmis.ozet("stat-average"));
        assertEquals("1", gecmis.ozet("stat-high"));
        gecmis.temizle();
    }

    @Test
    @Order(11)
    @DisplayName("Bir tarayıcıdaki analiz geçmişi başka bir tarayıcıda görünmez")
    @Tag("G-22")
    void gecmisTarayiciyaOzeldir() {
        AnalizSayfasi analiz = new AnalizSayfasi(driver).ac();
        analiz.mesajYaz("hemen").analizEt();
        analiz.puan();

        WebDriver ilk = driver;
        tarayiciyiAc(); // ayrı profil: yeni bir ziyaretçi
        try {
            assertTrue(new GecmisSayfasi(driver).ac().bosDurumGorunuyor());
        } finally {
            driver.quit();
            driver = ilk;
        }

        assertEquals(1, new GecmisSayfasi(driver).ac().kayitSayisi());
    }

    @Test
    @Order(12)
    @DisplayName("Geçmişte arama ve seviye süzgeci listeyi daraltır; eşleşme yoksa bilgi verir")
    @Tag("G-27")
    void gecmisteAramaVeSuzgec() {
        GecmisSayfasi gecmis = ikiKayitliGecmis();

        gecmis.ara("BIT.LY");
        assertEquals(List.of("Hemen tıklayın: bit.ly/abc123"), gecmis.ozetler());
        gecmis.ara("");
        gecmis.seviyeSec("DUSUK");
        assertEquals(List.of("toplanti yarin"), gecmis.ozetler());
        gecmis.ara("bit.ly");
        assertTrue(gecmis.eslesmeYokGorunuyor());
    }

    @Test
    @Order(13)
    @DisplayName("Tek kayıt silinince yalnızca o kayıt gider ve sayfa yenilenince geri gelmez")
    @Tag("G-25")
    void gecmistenTekKayitSilinir() {
        GecmisSayfasi gecmis = ikiKayitliGecmis();

        gecmis.ilkKaydiSil();

        assertEquals(List.of("toplanti yarin"), gecmis.ozetler());
        assertEquals(List.of("toplanti yarin"), gecmis.ac().ozetler());
    }

    private GecmisSayfasi ikiKayitliGecmis() {
        AnalizSayfasi analiz = new AnalizSayfasi(driver).ac();
        analiz.mesajYaz("toplanti yarin").analizEt();
        assertEquals("0/100", analiz.puan());
        analiz.mesajYaz("Hemen tıklayın: bit.ly/abc123").analizEt();
        assertEquals("60/100", analiz.puan());
        analiz.menudenGit("gecmis");
        baslikBekle("Analiz geçmişi");
        return new GecmisSayfasi(driver).yuklenmeyiBekle();
    }

    @Test
    @Order(14)
    @DisplayName("Rehber: 7 dolandırıcılık türü ve 5 adım görünür; bağlantı analize götürür")
    @Tag("G-38")
    void rehberTurleriVeAdimlariGosterir() {
        RehberSayfasi rehber = new RehberSayfasi(driver).ac();

        assertEquals("Dolandırıcılık rehberi", rehber.baslik());
        assertEquals(7, rehber.turSayisi());
        assertEquals(5, rehber.adimSayisi());
        rehber.analizeGit();
        baslikBekle("Tehdit analiz konsolu");
    }

    @Test
    @Order(15)
    @DisplayName("Test et: 8 soru cevaplanır, doğru cevaplar sayılır ve test baştan başlatılabilir")
    @Tag("G-39")
    void testEtSkoruSayar() {
        TestSayfasi test = new TestSayfasi(driver).ac();

        // Hep "Dolandırıcılık" denirse 8 sorunun 6'sı doğrudur (2. ve 7. soru güvenli).
        for (int soru = 1; soru <= 8; soru++) {
            assertEquals("SORU " + soru + "/8", test.ilerleme().toUpperCase(java.util.Locale.ROOT));
            test.dolandiricilikDe();
            assertTrue(test.geriBildirim().startsWith(soru == 2 || soru == 7 ? "Yanlış." : "Doğru!"));
            test.sonraki();
        }

        assertEquals("6/8", test.skor());
        test.bastanBasla();
        assertEquals("SORU 1/8", test.ilerleme().toUpperCase(java.util.Locale.ROOT));
    }

    /** Diğer testleri bozmaması için en sonda çalışır: backend'i kapatır. */
    @Test
    @Order(99)
    @DisplayName("Sunucu kapalıyken Geçmiş sayfası 'Sunucuya ulaşılamadı' uyarısı verir")
    @Tag("G-42")
    void sunucuKapaliykenGecmisUyariGosterir() {
        ORTAM.backendiDurdur();

        GecmisSayfasi gecmis = new GecmisSayfasi(driver).ac();

        assertEquals("Sunucuya ulaşılamadı", gecmis.hataMesaji());
    }
}
