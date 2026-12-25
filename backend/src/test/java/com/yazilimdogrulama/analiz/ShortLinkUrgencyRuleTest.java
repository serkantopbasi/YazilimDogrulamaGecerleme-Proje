package com.yazilimdogrulama.analiz;

import org.junit.jupiter.api.Tag;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@Tag("R11")
class ShortLinkUrgencyRuleTest {

    private final ShortLinkUrgencyRule rule = new ShortLinkUrgencyRule();

    @ParameterizedTest
    @ValueSource(strings = {
            "hesabiniz kapanacak, hemen tiklayin: https://bit.ly/abc123",
            "hemen tiklayin: bit.ly/abc123",
            "acil: tinyurl.com/xyz",
            "son dakika! cutt.ly/a"})
    void kisaBaglantiVeAceleyiYakalar(String text) {
        assertTrue(rule.matches(text));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "hemen tiklayin: https://example.com/x",
            "bit.ly/abc123 adresine bak",
            "hemen gel, kontrol.com sitesi acik",
            "acil: ali@bit.ly adresine yaz"})
    void tekBasinaAceleVeyaKisaBaglantiYakalamaz(String text) {
        assertFalse(rule.matches(text));
    }
}
