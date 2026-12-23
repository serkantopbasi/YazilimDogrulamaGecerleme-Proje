package com.yazilimdogrulama.e2e;

import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

/** Page Object: /gecmis (analiz geçmişi). */
class GecmisSayfasi extends SiteSayfasi {

    GecmisSayfasi(WebDriver driver) {
        super(driver);
    }

    @Override
    GecmisSayfasi ac() {
        super.ac();
        return this;
    }

    @Override
    protected String yol() {
        return "/gecmis";
    }

    @Override
    protected By yuklenmeGostergesi() {
        return By.tagName("h1");
    }

    /** Yükleme bitene kadar bekler: ya liste ya boş durum ya da hata görünür. */
    GecmisSayfasi yuklenmeyiBekle() {
        // Sonuç görünür olmalı: giriş animasyonu sırasında (opacity 0) Selenium yazıyı boş okur.
        bekleyici.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(
                "[data-testid=history-row], [data-testid=history-empty], [data-testid=error]")));
        return this;
    }

    boolean bosDurumGorunuyor() {
        yuklenmeyiBekle();
        return !driver.findElements(By.cssSelector("[data-testid=history-empty]")).isEmpty();
    }

    int kayitSayisi() {
        yuklenmeyiBekle();
        return driver.findElements(By.cssSelector("[data-testid=history-row]")).size();
    }

    List<String> ozetler() {
        yuklenmeyiBekle();
        return metinler("history-summary");
    }

    List<String> puanlar() {
        return metinler("history-score");
    }

    List<String> seviyeler() {
        return metinler("history-level");
    }

    /** Kayıt varsa temizler; boşsa buton kapalı olduğundan bir şey yapmaz. */
    GecmisSayfasi temizle() {
        yuklenmeyiBekle();
        var buton = driver.findElement(By.cssSelector("[data-testid=history-clear]"));
        if (buton.isEnabled()) {
            buton.click();
            bekleyici.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[data-testid=history-empty]")));
        }
        return this;
    }

    /** Özet kutusunun değeri (stat-total, stat-average, stat-high). */
    String ozet(String testId) {
        return bekleyici.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("[data-testid=" + testId + "]"))).getText();
    }

    String hataMesaji() {
        return bekleyici.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("[data-testid=error]"))).getText();
    }
}
