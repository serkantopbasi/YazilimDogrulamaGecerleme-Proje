package com.yazilimdogrulama.analiz;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class GirdiSinirlariTest {

    private final RiskAnalyzer analyzer = RiskAnalyzer.withDefaultRules();

    @ParameterizedTest
    @ValueSource(ints = {1, 4999, 5000})
    @DisplayName("Sınır değer: 5000 karaktere kadar metin analiz edilir")
    void sinirdakiMetinKabulEdilir(int length) {
        assertDoesNotThrow(() -> analyzer.analyze("a".repeat(length)));
    }

    @Test
    @DisplayName("Sınır değer: 5001 karakter reddedilir")
    void sinirUstuMetinReddedilir() {
        var e = assertThrows(IllegalArgumentException.class, () -> analyzer.analyze("a".repeat(5001)));
        assertEquals("Metin en fazla 5000 karakter olabilir", e.getMessage());
    }

    @ParameterizedTest
    @ValueSource(strings = {"a.", "ab.", "a-.", "hemen bit.ly/a ", "www.", "."})
    @DisplayName("Regresyon: tekrarlı girdide bağlantı arama yığını taşırmaz")
    void tekrarliGirdiCokertmez(String unit) {
        assertDoesNotThrow(() -> LinkFinder.links(unit.repeat(50_000)));
    }

    @ParameterizedTest
    @CsvSource({
            "paypal-giris.xyz., paypal-giris.xyz",
            "adres: abc.com.123, abc.com",
            "bit.ly/abc123 tikla, bit.ly/abc123",
            "site.xyz?a=1 bak, site.xyz?a=1",
            "a.b.c.evil.top, a.b.c.evil.top",
    })
    @DisplayName("Şemasız alan adı: nokta, sayı eki, yol ve alt alan adları doğru ayrılır")
    void semasizAlanAdiAyrilir(String text, String expected) {
        assertEquals(List.of(expected), LinkFinder.links(text));
    }

    @ParameterizedTest
    @ValueSource(strings = {"ali@bit.ly", "foo..evil.xyz", ".xyz", "3.14", "merhaba."})
    @DisplayName("Şemasız alan adı olmayan yazımlar bağlantı sayılmaz")
    void baglantiSayilmaz(String text) {
        assertEquals(List.of(), LinkFinder.links(text));
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "bak https://sikintili.xyz.|25",
            "bak https://sikintili.xyz, sonra yaz|25",
            "(www.sikintili.top)|25",
            "adres https://garantibbva.com.tr.|0",
            "adres https://garantibbva.com.tr, iyi gunler|0",
    })
    @DisplayName("Regresyon: cümle sonundaki noktalama alan adının parçası sayılmaz")
    void sondakiNoktalamaSonucuDegistirmez(String text, int score) {
        assertEquals(score, analyzer.analyze(text).score());
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "GARANTI-GIRIS.TOP|55",
            "https://SIKINTILI.CLICK|25",
            "HEMEN BIT.LY/abc123|60",
            "WWW.TINYURL.COM/x|25",
            "garanti\u2011giris.com|30",
    })
    @DisplayName("Regresyon: büyük harf ve tire benzeri karakter bağlantıyı gizlemez")
    void buyukHarfVeFarkliTireGizlemez(String text, int score) {
        assertEquals(score, analyzer.analyze(text).score());
    }

    @Test
    @DisplayName("Büyük harfli bağlantı özgün yazımıyla listelenir ve işaretlenir")
    void buyukHarfliBaglantiIsaretlenir() {
        var result = analyzer.analyze("bak BIT.LY/AbC");

        assertEquals(List.of("BIT.LY/AbC"), result.links());
        assertEquals(4, result.highlights().get(0).start());
        assertEquals(14, result.highlights().get(0).end());
    }
}
