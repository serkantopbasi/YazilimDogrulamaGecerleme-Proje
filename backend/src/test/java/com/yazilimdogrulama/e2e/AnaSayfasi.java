package com.yazilimdogrulama.e2e;

import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Page Object: / (tanıtım ana sayfası). */
class AnaSayfasi extends SiteSayfasi {

    AnaSayfasi(WebDriver driver) {
        super(driver);
    }

    @Override
    AnaSayfasi ac() {
        super.ac();
        return this;
    }

    @Override
    protected String yol() {
        return "";
    }

    @Override
    protected By yuklenmeGostergesi() {
        return By.cssSelector("[data-testid=hero-cta]");
    }

    void analizeGit() {
        driver.findElement(By.cssSelector("[data-testid=hero-cta]")).click();
    }

    void altCagridanAnalizeGit() {
        driver.findElement(By.cssSelector("[data-testid=bottom-cta]")).click();
    }

    boolean onizlemeGorunuyor() {
        return driver.findElement(By.cssSelector("[data-testid=hero-preview]")).isDisplayed();
    }

    /** Bölümler açılış animasyonuyla belirir; metin görünür olana kadar bekler. */
    List<String> adimBasliklari() {
        return bekleyici.until(d -> {
            List<String> basliklar = metinler("step-title");
            return !basliklar.isEmpty() && basliklar.stream().noneMatch(String::isEmpty) ? basliklar : null;
        });
    }

    int ozellikKartiSayisi() {
        return driver.findElements(By.cssSelector("[data-testid=feature-card]")).size();
    }

    int tanidigiIsaretSayisi() {
        return driver.findElements(By.cssSelector("[data-testid=landing-rules] li")).size();
    }
}
