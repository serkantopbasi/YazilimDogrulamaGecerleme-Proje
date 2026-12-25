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
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

/**
 * Uçtan uca testler: gerçek tarayıcıda, kullanıcının yaptığı gibi sayfayı açar,
 * mesaj yazar, "Analiz et"e basar ve ekranda görünen sonucu doğrular.
 * Çalıştırma: mvn verify -Pe2e   (önce frontend'i derleyin: cd frontend && npm run build)
 */
@Tag("e2e")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class GuvenliNetE2EIT {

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
    @Order(1)
    @DisplayName("Ana sayfa açılır: başlık, mesaj kutusu ve buton görünür, henüz sonuç yok")
    void anaSayfaAcilir() {
        assertEquals("Tehdit analiz konsolu", sayfa.baslik());
        assertFalse(sayfa.sonucGorunuyor(), "Analiz yapılmadan sonuç görünmemeli");
    }

    @Test
    @Order(2)
    @DisplayName("Zararsız mesaj: Düşük risk, 0/100 ve gerekçe yok")
    void zararsizMesajDusukRisk() {
        sayfa.mesajYaz("Merhaba, yarın saat 5'te toplantımız var.").analizEt();

        assertEquals("Düşük risk", sayfa.riskSeviyesi());
        assertEquals("0/100", sayfa.puan());
        assertTrue(sayfa.gerekceler().isEmpty());
    }

    @Test
    @Order(3)
    @DisplayName("Dolandırıcılık mesajı: Yüksek risk, 80/100 ve 3 gerekçe")
    @Tag("G-18")
    void dolandiricilikMesajiYuksekRisk() {
        sayfa.mesajYaz("Tebrikler! 50.000 TL kazandınız. Ödülünüzü almak için hemen bağlantıya "
                + "tıklayın ve banka bilgilerinizi girin.").analizEt();

        assertEquals("Yüksek risk", sayfa.riskSeviyesi());
        assertEquals("80/100", sayfa.puan());
        assertEquals(List.of("Ödül kazandığınız iddiası", "Banka veya kart bilgisi isteme", "Acele ettirme"),
                sayfa.gerekceler());
        assertEquals(List.of("R1", "R2", "R3"), sayfa.sinyalKimlikleri());
        assertEquals(List.of("+30", "+35", "+15"), sayfa.sinyalPuanlari());
    }

    @Test
    @Order(9)
    @DisplayName("Analiz motoru çevrimiçiyken sağ üstte 'Analiz motoru çevrimiçi' yazar")
    @Tag("G-42")
    void motorDurumuCevrimiciGosterilir() {
        assertEquals("Analiz motoru çevrimiçi", sayfa.motorDurumu("Analiz motoru çevrimiçi"));
    }

    @Test
    @Order(4)
    @DisplayName("Şüpheli bağlantı + acele: Orta risk, 40/100")
    void supheliBaglantiOrtaRisk() {
        sayfa.mesajYaz("Hesabınız askıya alınacak, hemen giriş yapın: http://paypal-giris.xyz/dogrula").analizEt();

        assertEquals("Orta risk", sayfa.riskSeviyesi());
        assertEquals("40/100", sayfa.puan());
        assertEquals(List.of("Acele ettirme", "Şüpheli bağlantı"), sayfa.gerekceler());
    }

    @Test
    @Order(5)
    @DisplayName("Boş mesaj: hata gösterilir, sonuç gösterilmez")
    @Tag("G-19")
    void bosMesajHataGosterir() {
        sayfa.analizEt();

        assertEquals("Metin bos olamaz", sayfa.hataMesaji());
        assertFalse(sayfa.sonucGorunuyor());
    }

    @Test
    @Order(6)
    @DisplayName("İkinci analiz önceki sonucun yerine geçer")
    void ikinciAnalizSonucuGunceller() {
        sayfa.mesajYaz("hemen").analizEt();
        assertEquals("15/100", sayfa.puan());

        sayfa.mesajYaz("Merhaba").analizEt();
        assertEquals("0/100", sayfa.puan());
    }

    @Test
    @Order(7)
    @DisplayName("Örnek mesaj butonu mesaj kutusunu doldurur ve analiz sonucu doğru gelir")
    void ornekMesajButonuKutuyuDoldurur() {
        sayfa.ornekSec("odul");

        assertTrue(sayfa.mesajKutusu().startsWith("Tebrikler! 50.000 TL kazandınız"));
        assertFalse(sayfa.sonucGorunuyor(), "Örnek seçmek tek başına analiz başlatmamalı");

        sayfa.analizEt();
        assertEquals("80/100", sayfa.puan());
    }

    @Test
    @Order(10)
    @DisplayName("Sahte kargo örneği: Yüksek risk, 60/100, R3 + R4 + R6 kuralları ve puanları")
    @Tag("R6")
    void sahteKargoOrnegiYuksekRisk() {
        sayfa.ornekSec("kargo").analizEt();

        assertEquals("Yüksek risk", sayfa.riskSeviyesi());
        assertEquals("60/100", sayfa.puan());
        assertEquals(List.of("R3", "R4", "R6"), sayfa.sinyalKimlikleri());
        assertEquals(List.of("+15", "+25", "+20"), sayfa.sinyalPuanlari());
    }

    @Test
    @Order(11)
    @DisplayName("Marka taklidi örneği: Orta risk, 30/100, yalnızca R10")
    @Tag("R10")
    void markaTaklidiOrnegiOrtaRisk() {
        sayfa.ornekSec("marka").analizEt();

        assertEquals("Orta risk", sayfa.riskSeviyesi());
        assertEquals("30/100", sayfa.puan());
        assertEquals(List.of("R10"), sayfa.sinyalKimlikleri());
        assertEquals(List.of("+30"), sayfa.sinyalPuanlari());
    }

    @Test
    @Order(12)
    @DisplayName("Kolay para vaadi örneği: Yüksek risk, 60/100, R5 + R9")
    @Tag("R9")
    void yatirimOrnegiYuksekRisk() {
        sayfa.ornekSec("yatirim").analizEt();

        assertEquals("60/100", sayfa.puan());
        assertEquals(List.of("R5", "R9"), sayfa.sinyalKimlikleri());
        assertEquals(List.of("+30", "+30"), sayfa.sinyalPuanlari());
    }

    @Test
    @Order(13)
    @DisplayName("Sahte kiralık ilan örneği: Orta risk, 50/100, R4 + R7")
    @Tag("R7")
    void sahteKiralikIlanOrtaRisk() {
        sayfa.ornekSec("kira").analizEt();

        assertEquals("Orta risk", sayfa.riskSeviyesi());
        assertEquals("50/100", sayfa.puan());
        assertEquals(List.of("R4", "R7"), sayfa.sinyalKimlikleri());
        assertEquals(List.of("+25", "+25"), sayfa.sinyalPuanlari());
    }

    @Test
    @Order(14)
    @DisplayName("Sahte iş ilanı örneği: Orta risk, 40/100, R3 + R8")
    @Tag("R8")
    void sahteIsIlaniOrtaRisk() {
        sayfa.ornekSec("is").analizEt();

        assertEquals("Orta risk", sayfa.riskSeviyesi());
        assertEquals("40/100", sayfa.puan());
        assertEquals(List.of("R3", "R8"), sayfa.sinyalKimlikleri());
        assertEquals(List.of("+15", "+25"), sayfa.sinyalPuanlari());
    }

    @Test
    @Order(15)
    @DisplayName("Kısaltılmış bağlantı + acele: Yüksek risk, 60/100, R3 + R4 + R11")
    @Tag("R11")
    void kisaltilmisBaglantiVeAceleYuksekRisk() {
        sayfa.mesajYaz("Hesabınız kapanacak, hemen tıklayın: https://bit.ly/abc123").analizEt();

        assertEquals("Yüksek risk", sayfa.riskSeviyesi());
        assertEquals("60/100", sayfa.puan());
        assertEquals(List.of("R3", "R4", "R11"), sayfa.sinyalKimlikleri());
        assertEquals(List.of("+15", "+25", "+20"), sayfa.sinyalPuanlari());
    }

    @Test
    @Order(8)
    @DisplayName("Karakter sayacı yazılan metne göre güncellenir")
    @Tag("G-06")
    void karakterSayaciGuncellenir() {
        assertEquals("0 karakter", sayfa.karakterSayaci());

        sayfa.mesajYaz("hemen");

        assertEquals("5 karakter", sayfa.karakterSayaci());
    }

    /** Diğer testleri bozmaması için en sonda çalışır: backend'i kapatır. */
    @Test
    @Order(99)
    @DisplayName("Sunucu kapalıyken: 'Sunucuya ulaşılamadı' uyarısı görünür")
    @Tag("G-42")
    void sunucuKapaliykenUyariGosterir() {
        ORTAM.backendiDurdur();

        sayfa.mesajYaz("Merhaba").analizEt();

        assertEquals("Sunucuya ulaşılamadı", sayfa.hataMesaji());
        assertEquals("Analiz motoru çevrimdışı", sayfa.motorDurumu("Analiz motoru çevrimdışı"));
    }

    @Test
    @DisplayName("5000 karakter aşılınca sayaç uyarır ve analiz düğmesi kapanır")
    @Tag("G-06")
    void uzunMetinAnalizEdilemez() {
        sayfa.mesajYaz("a".repeat(5000));
        assertTrue(sayfa.analizDugmesiAcik());

        sayfa.mesajYaz("a".repeat(5001));

        assertEquals("5001 karakter (en fazla 5000)", sayfa.karakterSayaci());
        assertFalse(sayfa.analizDugmesiAcik());
    }
}
