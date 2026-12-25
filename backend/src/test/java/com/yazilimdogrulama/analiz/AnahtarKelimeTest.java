package com.yazilimdogrulama.analiz;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Gereksinimlerde adı geçen her anahtar ifade kendi kuralını tetikler (eşdeğerlik sınıflarının tamamı). */
class AnahtarKelimeTest {

    private final RiskAnalyzer analyzer = RiskAnalyzer.withDefaultRules();

    private boolean tetiklenir(String kural, String metin) {
        return analyzer.analyze(metin).signals().stream().anyMatch(s -> s.id().equals(kural));
    }

    @Tag("R1")
    @ParameterizedTest
    @CsvSource({"kazandınız", "ödül", "çekiliş", "hediye"})
    void r1(String ifade) {
        assertTrue(tetiklenir("R1", "bak " + ifade + " bak"));
    }

    @Tag("R2")
    @ParameterizedTest
    @CsvSource({"banka bilgi", "kart numara", "kart bilgi", "şifreniz", "cvv", "doğrulama kodu", "tc kimlik"})
    void r2(String ifade) {
        assertTrue(tetiklenir("R2", "bak " + ifade + " bak"));
    }

    @Tag("R3")
    @ParameterizedTest
    @CsvSource({"hemen", "acil", "son dakika", "askıya", "24 saat"})
    void r3(String ifade) {
        assertTrue(tetiklenir("R3", "bak " + ifade + " bak"));
    }

    @Tag("R4")
    @ParameterizedTest
    @CsvSource({"a.xyz", "a.top", "a.click", "a.icu", "a.tk", "bit.ly/a", "tinyurl.com/a", "t.co/a", "cutt.ly/a",
            "http://10.1.2.3/a"})
    void r4(String adres) {
        assertTrue(tetiklenir("R4", "bak " + adres));
    }

    @Tag("R5")
    @ParameterizedTest
    @CsvSource({"gönder", "paylaş", "girin", "yazın", "bildir", "iletin", "doğrula", "güncelle"})
    void r5HerTalepFiili(String fiil) {
        for (String konu : new String[] {"iban", "hesap numara", "hesap no"}) {
            assertTrue(tetiklenir("R5", konu + " " + fiil), konu);
        }
    }

    @Tag("R7")
    @ParameterizedTest
    @CsvSource({"kapora", "ön ödeme", "depozito", "peşin", "havale"})
    void r7HerOdemeIfadesi(String ifade) {
        assertTrue(tetiklenir("R7", "satılık " + ifade));
    }

    @Tag("R8")
    @ParameterizedTest
    @CsvSource({"iş ilanı", "iş fırsatı", "evden çalış", "ek gelir", "part time", "işe alım"})
    void r8HerIlanIfadesi(String ifade) {
        assertTrue(tetiklenir("R8", ifade + " kayıt ücreti"));
    }

    @Tag("R8")
    @ParameterizedTest
    @CsvSource({"günlük kazanç", "kayıt ücreti", "başlangıç ücreti", "evrak ücreti", "ön ödeme", "kapora"})
    void r8HerUcretIfadesi(String ifade) {
        assertTrue(tetiklenir("R8", "iş ilanı " + ifade));
    }

    @Tag("R9")
    @ParameterizedTest
    @CsvSource({"garantili kazanç", "garantili getiri", "garantili kâr", "kesin kazanç", "kolay para", "hızlı para",
            "katlayın", "kat kazan", "risksiz", "yatırım yap"})
    void r9(String ifade) {
        assertTrue(tetiklenir("R9", "bak " + ifade + " bak"));
    }

    @Tag("G-02")
    @Test
    @DisplayName("Hiçbir kural tek başına 35 puanı aşmaz")
    void tekKuralEnFazla35() {
        var hepsi = analyzer.analyze("kazandınız banka bilgi hemen http://x.xyz http://bit.ly/a iban gönder kargo "
                + "teslim edilemedi kiralık kapora iş ilanı kayıt ücreti garantili kazanç http://garanti-giris.com");

        assertEquals(35, hepsi.signals().stream().mapToInt(Signal::points).max().orElseThrow());
    }
}
