package com.yazilimdogrulama.e2e;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

/** Page Object: /test ("Test et" yarışması). */
class TestSayfasi extends SiteSayfasi {

    TestSayfasi(WebDriver driver) {
        super(driver);
    }

    @Override
    TestSayfasi ac() {
        super.ac();
        return this;
    }

    @Override
    protected String yol() {
        return "/test";
    }

    @Override
    protected By yuklenmeGostergesi() {
        return By.tagName("h1");
    }

    private String metin(String testId) {
        return bekleyici.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("[data-testid=" + testId + "]"))).getText();
    }

    private void tikla(String testId) {
        bekleyici.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("[data-testid=" + testId + "]"))).click();
    }

    void seviyeSec(String seviye) {
        tikla("quiz-level-" + seviye);
    }

    String ilerleme() {
        return metin("quiz-progress");
    }

    void dolandiricilikDe() {
        tikla("quiz-scam");
    }

    String geriBildirim() {
        return metin("quiz-feedback");
    }

    void sonraki() {
        tikla("quiz-next");
    }

    String skor() {
        return metin("quiz-score");
    }

    void bastanBasla() {
        tikla("quiz-restart");
    }
}
