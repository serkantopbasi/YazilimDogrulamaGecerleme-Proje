package com.yazilimdogrulama.analiz;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class SuspiciousLinkRuleTest {

    private final SuspiciousLinkRule rule = new SuspiciousLinkRule();

    @ParameterizedTest
    @ValueSource(strings = {
            "giris yap: http://paypal-secure-login.xyz/odeme",
            "tikla https://bit.ly/abc123",
            "http://192.168.1.10/giris",
            "www.banka-guvenlik.top"})
    void supheliBaglantilariYakalar(String text) {
        assertTrue(rule.matches(text));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "https://www.turkiye.gov.tr/giris",
            "bugun hava cok guzel",
            "https://example.com/xyz"})
    void normalMetniYakalamaz(String text) {
        assertFalse(rule.matches(text));
    }
}
