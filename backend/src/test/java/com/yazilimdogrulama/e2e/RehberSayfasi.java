package com.yazilimdogrulama.e2e;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

/** Page Object: /rehber (dolandırıcılık rehberi). */
class RehberSayfasi extends SiteSayfasi {

    RehberSayfasi(WebDriver driver) {
        super(driver);
    }

    @Override
    RehberSayfasi ac() {
        super.ac();
        return this;
    }

    @Override
    protected String yol() {
        return "/rehber";
    }

    @Override
    protected By yuklenmeGostergesi() {
        return By.tagName("h1");
    }

    int turSayisi() {
        return metinler("scam-type").size();
    }

    int adimSayisi() {
        return metinler("help-step").size();
    }

    void analizeGit() {
        driver.findElement(By.cssSelector("[data-testid=guide-analyze]")).click();
    }
}
