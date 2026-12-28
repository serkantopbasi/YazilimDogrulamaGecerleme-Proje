package com.yazilimdogrulama.e2e;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/** Geri bildirim, yapay zekâ açıklaması (sahte LLM) ve istatistik sayfası gerçek tarayıcıda. */
@Tag("e2e")
class OzellikE2EIT {

    private static final TestOrtami ORTAM = new TestOrtami();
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
        driver = Tarayici.ac();
    }

    @AfterEach
    void tarayiciyiKapat() {
        if (driver != null) driver.quit();
    }

    private String metin(String testId) {
        return new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[data-testid=" + testId + "]")))
                .getText();
    }

    private void tikla(String testId) {
        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.elementToBeClickable(By.cssSelector("[data-testid=" + testId + "]")))
                .click();
    }

    @Test
    @Tag("G-49")
    void aciklamaIstenincePuanDegismeden() {
        new AnalizSayfasi(driver).ac().ornekSec("kargo").analizEt();
        tikla("explain-button");

        assertEquals(TestOrtami.ACIKLAMA, metin("explanation"));
        assertEquals("60/100", metin("score"));
    }

    @Test
    @Tag("G-46")
    void yanlisSonucBildirilir() {
        new AnalizSayfasi(driver).ac().ornekSec("zararsiz").analizEt();
        tikla("feedback-open");
        tikla("feedback-scam");

        assertTrue(metin("feedback-thanks").startsWith("Teşekkürler"));
    }

    @Test
    @Tag("G-48")
    void istatistikSayfasiAnalizleriSayar() {
        AnalizSayfasi analiz = new AnalizSayfasi(driver).ac();
        analiz.ornekSec("kargo").analizEt();
        analiz.puan();

        driver.findElement(By.cssSelector("[data-testid=nav-istatistik]")).click();

        assertTrue(metin("stats-total").contains("1"));
        assertEquals("R3", metin("stats-rule-id"));
        assertEquals(3, driver.findElements(By.cssSelector("[data-testid=stats-rule]")).size());
    }
}
