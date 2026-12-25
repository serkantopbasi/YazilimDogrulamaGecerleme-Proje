package com.yazilimdogrulama.analiz;

import org.junit.jupiter.api.Tag;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@Tag("R10")
class BrandImpersonationRuleTest {

    private final BrandImpersonationRule rule = new BrandImpersonationRule();

    @ParameterizedTest
    @ValueSource(strings = {
            "giris: http://paypa1.com/login",
            "giris: http://paypa1-giris.com",
            "https://g00gle.com.tr/hesap",
            "http://garant1-giris.com/onay",
            "http://garanti-giris.com/onay",
            "dogrula: garanti-giris.com/onay",
            "https://www.e-devlet-giris.xyz",
            "http://edevlet-sorgu.net/tc",
            "http://akbank-mobil.com.tr",
            "http://1sbank-giris.com",
            "https://ziraat.guvenli-odeme.com/giris"})
    void markaTaklidiAlanAdlariniYakalar(String text) {
        assertTrue(rule.matches(text), text);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "https://www.turkiye.gov.tr/giris",
            "https://www.garantibbva.com.tr/tr/bireysel",
            "https://www.paypal.com/signin",
            "https://sube.ziraatbank.com.tr",
            "https://www.google.com/search?q=garanti",
            "http://paypal-giris.xyz/dogrula",
            "https://example.com/paypa1",
            "garanti bankasindan merhaba",
            "http://x.com:8080/garanti"})
    void gercekAlanAdiVeBaglantisizMetniYakalamaz(String text) {
        assertFalse(rule.matches(text), text);
    }

    @Test
    void gercekAlanAdiArroTesindeSonrakiKisimdir() {
        assertFalse(rule.matches("http://garanti.com@evil.com/x"), "alan adi evil.com, marka yok");
        assertTrue(rule.matches("http://kullanici@garanti-giris.com"), "alan adi garanti-giris.com");
    }
}
