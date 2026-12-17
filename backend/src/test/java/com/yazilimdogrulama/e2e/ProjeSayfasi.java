package com.yazilimdogrulama.e2e;

import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Page Object: /proje (CI/CD akışı). */
class ProjeSayfasi extends SiteSayfasi {

    ProjeSayfasi(WebDriver driver) {
        super(driver);
    }

    @Override
    ProjeSayfasi ac() {
        super.ac();
        return this;
    }

    @Override
    protected String yol() {
        return "/proje";
    }

    @Override
    protected By yuklenmeGostergesi() {
        return By.cssSelector("[data-testid=pipeline]");
    }

    /** Pipeline adımlarının başlıkları, çalışma sırasıyla. */
    List<String> adimlar() {
        return metinler("pipeline-title");
    }
}
