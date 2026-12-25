package com.yazilimdogrulama.e2e;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

/** E2E tarayıcısı: varsayılan Chrome, E2E_BROWSER=firefox ile Firefox. İkisi de penceresiz çalışır. */
final class Tarayici {

    private Tarayici() {}

    static WebDriver ac() {
        return ac(false);
    }

    /** @param hareketsiz açılış animasyonlarını kapatır (yarı saydam yazıda kontrast yanlış ölçülmesin) */
    static WebDriver ac(boolean hareketsiz) {
        String ad = System.getenv().getOrDefault("E2E_BROWSER", "chrome");
        return switch (ad) {
            case "chrome" -> {
                ChromeOptions secenekler = new ChromeOptions();
                secenekler.addArguments("--headless=new", "--no-sandbox", "--disable-gpu", "--window-size=1280,900");
                if (hareketsiz) secenekler.addArguments("--force-prefers-reduced-motion");
                yield new ChromeDriver(secenekler);
            }
            case "firefox" -> {
                FirefoxOptions secenekler = new FirefoxOptions();
                secenekler.addArguments("-headless", "--width=1280", "--height=900");
                if (hareketsiz) secenekler.addPreference("ui.prefersReducedMotion", 1);
                yield new FirefoxDriver(secenekler);
            }
            default -> throw new IllegalArgumentException("E2E_BROWSER chrome veya firefox olmali: " + ad);
        };
    }
}
