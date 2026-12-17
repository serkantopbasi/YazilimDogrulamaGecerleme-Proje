package com.yazilimdogrulama.e2e;

import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Page Object: /nasil-calisir (kurallar ve seviyeler). */
class NasilCalisirSayfasi extends SiteSayfasi {

    NasilCalisirSayfasi(WebDriver driver) {
        super(driver);
    }

    @Override
    NasilCalisirSayfasi ac() {
        super.ac();
        return this;
    }

    @Override
    protected String yol() {
        return "/nasil-calisir";
    }

    @Override
    protected By yuklenmeGostergesi() {
        return By.cssSelector("[data-testid=rules]");
    }

    List<String> kuralKimlikleri() {
        return metinler("rule-id");
    }

    List<String> kuralPuanlari() {
        return metinler("rule-points");
    }

    int seviyeKartiSayisi() {
        return driver.findElements(By.cssSelector("[data-testid=level-card]")).size();
    }
}
