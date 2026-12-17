package com.yazilimdogrulama.e2e;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Page Object: var olmayan bir adres açılınca görünen 404 sayfası. */
class BulunamadiSayfasi extends SiteSayfasi {

    private final String adres;

    BulunamadiSayfasi(WebDriver driver, String adres) {
        super(driver);
        this.adres = adres;
    }

    @Override
    BulunamadiSayfasi ac() {
        super.ac();
        return this;
    }

    @Override
    protected String yol() {
        return adres;
    }

    @Override
    protected By yuklenmeGostergesi() {
        return By.cssSelector("[data-testid=not-found-code]");
    }

    String kod() {
        return driver.findElement(By.cssSelector("[data-testid=not-found-code]")).getText();
    }

    void anaSayfayaDon() {
        driver.findElement(By.cssSelector("[data-testid=not-found-home]")).click();
    }
}
