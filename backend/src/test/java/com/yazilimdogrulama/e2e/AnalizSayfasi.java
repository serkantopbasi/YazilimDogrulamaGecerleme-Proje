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
        return "/analiz";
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

    boolean analizDugmesiAcik() {
        return driver.findElement(By.cssSelector("[data-testid=analyze-button]")).isEnabled();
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

    // --- Sonuç: işaretli mesaj, bağlantılar, rapor ---

    List<String> isaretliIfadeler() {
        bekleyici.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[data-testid=highlighted-message]")));
        return metinler("highlight");
    }

    AnalizSayfasi hedefleriKontrolEt() {
        bekleyici.until(ExpectedConditions.elementToBeClickable(By.cssSelector("[data-testid=follow-links]"))).click();
        return this;
    }

    String baglantiHedefi() {
        return metin("link-destination");
    }

    /** window.print'i sayaca çevirir, düğmeye basar ve çağrı sayısını döner. */
    long yazdirDugmesineBas() {
        var js = (org.openqa.selenium.JavascriptExecutor) driver;
        js.executeScript("window.__yazdirma = 0; window.print = () => window.__yazdirma++;");
        bekleyici.until(ExpectedConditions.elementToBeClickable(By.cssSelector("[data-testid=print-report]"))).click();
        return (Long) js.executeScript("return window.__yazdirma;");
    }

    // --- Bağlantı izleme kartı ---

    AnalizSayfasi izlenecekBaglantiYaz(String adres) {
        var kutu = driver.findElement(By.cssSelector("[data-testid=trace-input]"));
        kutu.clear();
        kutu.sendKeys(adres);
        return this;
    }

    AnalizSayfasi izle() {
        driver.findElement(By.cssSelector("[data-testid=trace-button]")).click();
        return this;
    }

    boolean izleDugmesiAktif() {
        return driver.findElement(By.cssSelector("[data-testid=trace-button]")).isEnabled();
    }

    String izlemeKutusu() {
        return driver.findElement(By.cssSelector("[data-testid=trace-input]")).getDomProperty("value");
    }

    AnalizSayfasi mesajdakiBaglantiyiAl() {
        bekleyici.until(ExpectedConditions.elementToBeClickable(By.cssSelector("[data-testid=trace-from-message]")))
                .click();
        return this;
    }

    /** İzleme sonucu görünene kadar bekler; zincirdeki alan adları sırayla döner. */
    List<String> zincirAlanAdlari() {
        bekleyici.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[data-testid=trace-result]")));
        return metinler("trace-hop-host");
    }

    List<String> zincirDurumKodlari() {
        return metinler("trace-hop-status");
    }

    String sonDurakAlanAdi() {
        return metin("trace-final-host");
    }

    boolean alanAdiDegistiUyarisiVar() {
        return !driver.findElements(By.cssSelector("[data-testid=trace-host-changed]")).isEmpty();
    }

    String izlemeHatasi() {
        return metin("trace-error");
    }

    private String metin(String testId) {
        return bekleyici.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("[data-testid=" + testId + "]"))).getText();
    }
}
