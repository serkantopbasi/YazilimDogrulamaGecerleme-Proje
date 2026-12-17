package com.yazilimdogrulama.e2e;

import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

/** Page Object: ana sayfadaki elemanlar ve kullanıcı eylemleri tek yerde toplanır. */
class AnalizSayfasi extends SiteSayfasi {

    AnalizSayfasi(WebDriver driver) {
        super(driver);
    }

    @Override
    AnalizSayfasi ac() {
        super.ac();
        return this;
    }

    @Override
    protected String yol() {
        return "";
    }

    @Override
    protected By yuklenmeGostergesi() {
        return By.cssSelector("[data-testid=message-input]");
    }

    AnalizSayfasi mesajYaz(String metin) {
        var kutu = driver.findElement(By.cssSelector("[data-testid=message-input]"));
        kutu.clear();
        kutu.sendKeys(metin);
        return this;
    }

    /** Örnek mesaj butonuna tıklar (id: odul, baglanti, kargo, yatirim, marka, kira, is, zararsiz). Mesaj kutusunu doldurur. */
    AnalizSayfasi ornekSec(String id) {
        driver.findElement(By.cssSelector("[data-testid=example-" + id + "]")).click();
        return this;
    }

    String mesajKutusu() {
        return driver.findElement(By.cssSelector("[data-testid=message-input]")).getDomProperty("value");
    }

    String karakterSayaci() {
        return metin("char-count");
    }

    AnalizSayfasi analizEt() {
        driver.findElement(By.cssSelector("[data-testid=analyze-button]")).click();
        return this;
    }

    String riskSeviyesi() {
        return metin("level");
    }

    String puan() {
        return metin("score");
    }

    List<String> gerekceler() {
        bekleyici.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[data-testid=result]")));
        return driver.findElements(By.cssSelector("[data-testid=reason-text]")).stream()
                .map(e -> e.getText()).toList();
    }

    /** Sinyal satırlarındaki kural kimlikleri, örn. [R1, R2, R3]. */
    List<String> sinyalKimlikleri() {
        return metinler("signal-id");
    }

    /** Sinyal satırlarındaki puan katkıları, örn. [+30, +35, +15]. */
    List<String> sinyalPuanlari() {
        return metinler("signal-points");
    }

    /** Sağ üstteki motor durumu yazısı. Sayfa yüklenince sağlık kontrolü bitene kadar bekler. */
    String motorDurumu(String beklenen) {
        bekleyici.until(ExpectedConditions.textToBe(By.cssSelector("[data-testid=engine-status]"), beklenen));
        return metin("engine-status");
    }

    String hataMesaji() {
        return metin("error");
    }

    boolean sonucGorunuyor() {
        return !driver.findElements(By.cssSelector("[data-testid=result]")).isEmpty();
    }

    private String metin(String testId) {
        return bekleyici.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("[data-testid=" + testId + "]"))).getText();
    }
}
