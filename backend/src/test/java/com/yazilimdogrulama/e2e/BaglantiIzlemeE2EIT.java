package com.yazilimdogrulama.e2e;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

/**
 * "Bağlantı nereye gidiyor?" kartı: kullanıcı bağlantıyı yapıştırır, düğmeye basar, yönlendirme zincirini görür.
 * Hedef, TestOrtami'ndaki yerel sahte sunucudur. Çalıştırma: mvn verify -Pe2e
 */
@Tag("e2e")
class BaglantiIzlemeE2EIT {

    private static final TestOrtami ORTAM = new TestOrtami();

    private WebDriver driver;
    private AnalizSayfasi sayfa;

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
        sayfa = new AnalizSayfasi(driver).ac();
    }

    @AfterEach
    void tarayiciyiKapat() {
        if (driver != null) driver.quit();
    }

    @Test
    @DisplayName("Yönlendiren bağlantı adım adım gösterilir ve alan adı değişimi uyarılır")
    @Tag("G-29")
    void yonlendirmeZinciriGorunur() {
        sayfa.izlenecekBaglantiYaz(ORTAM.yonlendirenAdres()).izle();

        assertEquals(List.of("127.0.0.1", "localhost"), sayfa.zincirAlanAdlari());
        assertEquals(List.of("302", "200"), sayfa.zincirDurumKodlari());
        assertEquals("localhost", sayfa.sonDurakAlanAdi());
        assertTrue(sayfa.alanAdiDegistiUyarisiVar(), "Alan adı değiştiği için uyarı görünmeli");
    }

    @Test
    @DisplayName("Mesajdaki bağlantı tek tıkla izleme kutusuna alınır")
    @Tag("G-29")
    void mesajdakiBaglantiAlinir() {
        sayfa.mesajYaz("Paketiniz bekliyor, hemen tıklayın: " + ORTAM.yonlendirenAdres());

        sayfa.mesajdakiBaglantiyiAl();

        assertEquals(ORTAM.yonlendirenAdres(), sayfa.izlemeKutusu());
        sayfa.izle();
        assertEquals("localhost", sayfa.zincirAlanAdlari().get(1));
    }

    @Test
    @DisplayName("Boş kutuda düğme kapalıdır; yazınca açılır")
    void bosKutudaDugmeKapali() {
        assertFalse(sayfa.izleDugmesiAktif());

        sayfa.izlenecekBaglantiYaz("bit.ly/abc123");

        assertTrue(sayfa.izleDugmesiAktif());
    }

    @Test
    @DisplayName("Desteklenmeyen adres türü anlaşılır bir hata verir")
    @Tag("G-35")
    void desteklenmeyenAdresHataVerir() {
        sayfa.izlenecekBaglantiYaz("ftp://ornek.com/dosya").izle();

        assertTrue(sayfa.izlemeHatasi().contains("http"));
    }

    @Test
    @DisplayName("Sonuçta riskli ifadeler mesajın üzerinde işaretlenir")
    @Tag("G-14")
    void riskliIfadelerIsaretlenir() {
        sayfa.mesajYaz("Ödül kazandınız, hemen gelin").analizEt();

        assertEquals(List.of("Ödül", "kazandınız", "hemen"), sayfa.isaretliIfadeler());
    }

    @Test
    @DisplayName("Mesajdaki bağlantının hedefi isteğe bağlı olarak kontrol edilir")
    @Tag("R12")
    void baglantiHedefiKontrolEdilir() {
        sayfa.mesajYaz("Bakın: " + ORTAM.yonlendirenAdres()).analizEt();

        sayfa.hedefleriKontrolEt();

        assertTrue(sayfa.baglantiHedefi().contains("localhost"));
        assertTrue(sayfa.baglantiHedefi().contains("alan adı değişiyor"));
    }

    @Test
    @DisplayName("Rapor yazdırma düğmesi tarayıcının yazdırma penceresini açar")
    @Tag("G-16")
    void raporYazdirilir() {
        sayfa.mesajYaz("hemen").analizEt();

        assertEquals(1, sayfa.yazdirDugmesineBas());
    }
}
