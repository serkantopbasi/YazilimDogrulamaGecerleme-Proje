package com.yazilimdogrulama.analiz;

import org.junit.jupiter.api.Tag;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@Tag("R4")
class SuspiciousLinkRuleTest {

    private final SuspiciousLinkRule rule = new SuspiciousLinkRule();

    @ParameterizedTest
    @ValueSource(strings = {
            "giris yap: http://paypal-secure-login.xyz/odeme",
            "tikla https://bit.ly/abc123",
            "http://192.168.1.10/giris",
            "www.banka-guvenlik.top",
            "hemen tikla: bit.ly/abc123",
            "Garanti kazanc! tinyurl.com/xyz",
            "paypal-giris.xyz",
            "giris: odeme-onay.click/dogrula.",
            "kisa: cutt.ly/a ve t.co/b"})
    void supheliBaglantilariYakalar(String text) {
        assertTrue(rule.matches(text));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "https://www.turkiye.gov.tr/giris",
            "bugun hava cok guzel",
            "https://example.com/xyz",
            "kontrol.com sitesine bak",
            "mail: ali@bit.ly adresime yaz",
            "bu.sozcuk tek basina zararsiz",
            "toplanti 5.30 de, bitti.gorusuruz"})
    void normalMetniYakalamaz(String text) {
        assertFalse(rule.matches(text));
    }
}
