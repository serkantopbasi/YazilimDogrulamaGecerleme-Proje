package com.yazilimdogrulama.e2e;

import java.time.Duration;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/** Tüm sayfalarda ortak olan parçalar: üst menü, alt bilgi ve sayfa başlığı. Diğer sayfa nesneleri bunu genişletir. */
abstract class SiteSayfasi {

    protected final WebDriver driver;
    protected final WebDriverWait bekleyici;

    protected SiteSayfasi(WebDriver driver) {
        this.driver = driver;
        this.bekleyici = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    /** Sayfanın adresi (FRONTEND_URL'e eklenir). */
    protected abstract String yol();

    /** Sayfanın "yüklendi" sayılması için görünmesi gereken eleman. */
    protected abstract By yuklenmeGostergesi();

    SiteSayfasi ac() {
        driver.get(TestOrtami.FRONTEND_URL + yol());
        bekleyici.until(ExpectedConditions.visibilityOfElementLocated(yuklenmeGostergesi()));
        animasyonlariBekle(driver);
        return this;
    }

    /**
     * Giriş animasyonu veya geçiş sürerken öğeler yarı saydamdır: Selenium metni boş okur, axe ise renk karşıtlığını
     * yanlış ölçer.
     */
    static void animasyonlariBekle(WebDriver driver) {
        new WebDriverWait(driver, Duration.ofSeconds(10)).until(d -> (Boolean) ((JavascriptExecutor) d)
                .executeScript("return document.getAnimations().every(a => a.playState !== 'running')"));
    }

    String baslik() {
        return bekleyici.until(ExpectedConditions.visibilityOfElementLocated(By.tagName("h1"))).getText();
    }

    /** Menüdeki bağlantı yazıları, soldan sağa. */
    List<String> menuOgeleri() {
        return driver.findElements(By.cssSelector("[data-testid=nav] a")).stream().map(e -> e.getText()).toList();
    }

    /** Menüde şu an aktif (aria-current=page) olan öğenin yazısı. */
    String aktifMenuOgesi() {
        return driver.findElement(By.cssSelector("[data-testid=nav] a[aria-current=page]")).getText();
    }

    /** Menüden bir öğeye tıklar (id: analiz, gecmis, nasil-calisir). */
    void menudenGit(String id) {
        driver.findElement(By.cssSelector("[data-testid=nav-" + id + "]")).click();
    }

    void markayaTikla() {
        driver.findElement(By.cssSelector("[data-testid=brand]")).click();
    }

    boolean altBilgiGorunuyor() {
        return !driver.findElements(By.cssSelector("[data-testid=footer]")).isEmpty();
    }

    String adres() {
        return driver.getCurrentUrl();
    }

    protected List<String> metinler(String testId) {
        return driver.findElements(By.cssSelector("[data-testid=" + testId + "]")).stream()
                .map(e -> e.getText()).toList();
    }
}
