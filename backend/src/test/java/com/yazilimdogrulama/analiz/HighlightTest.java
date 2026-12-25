package com.yazilimdogrulama.analiz;

import org.junit.jupiter.api.Tag;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

/** İşaretlenecek aralıklar, bağlantı listesi ve R12 için adres denetimi. */
class HighlightTest {

    private final RiskAnalyzer analyzer = RiskAnalyzer.withDefaultRules();

    private List<String> isaretliler(String metin) {
        return analyzer.analyze(metin).highlights().stream().map(h -> metin.substring(h.start(), h.end())).toList();
    }

    @Test
    @Tag("G-14")
    void eslesenIfadelerOzgunYazimlaIsaretlenir() {
        assertEquals(List.of("KAZANDINIZ", "Hemen"), isaretliler("Para KAZANDINIZ. Hemen gelin"));
    }

    @Test
    @Tag("G-14")
    void ayniIfadeninHerGecisiIsaretlenir() {
        assertEquals(List.of("hemen", "hemen"), isaretliler("hemen gel hemen"));
    }

    @Test
    @Tag("G-14")
    void cakisanAraliklarBirlesirVeKurallarToplanir() {
        var h = analyzer.analyze("hemen bit.ly/abc").highlights();

        assertEquals(2, h.size());
        assertEquals(List.of("R3", "R11"), h.get(0).ruleIds());
        assertEquals(List.of("R4", "R11"), h.get(1).ruleIds());
    }

    @Test
    @Tag("G-14")
    void zararsizMetindeIsaretYoktur() {
        assertTrue(analyzer.analyze("yarın toplantı var").highlights().isEmpty());
    }

    @Test
    @Tag("G-14")
    void baglantilarNoktalamaOlmadanVeBuyukKucukHarfKorunarakListelenir() {
        assertEquals(List.of("bit.ly/AbC"), analyzer.analyze("Bak: bit.ly/AbC.").links());
    }

    @Test
    @Tag("G-14")
    void ayniBaglantiBirKezListelenir() {
        assertEquals(List.of("www.ornek.com"), analyzer.analyze("www.ornek.com ve www.ornek.com").links());
    }

    @Test
    @Tag("R12")
    void supheliHedefDenetimi() {
        assertTrue(RiskAnalyzer.isRiskyAddress("https://odeme.xyz/a"));
        assertTrue(RiskAnalyzer.isRiskyAddress("https://GARANTI-giris.com/"));
        assertFalse(RiskAnalyzer.isRiskyAddress("https://github.com/"));
    }

    @Test
    @Tag("G-04")
    void sinyalEklenincePuanYuzuGecmez() {
        var r = analyzer.analyze("kazandınız, şifreniz, hemen, http://a.xyz").withSignal(new Signal("R12", "x", 30));

        assertEquals(100, r.score());
        assertEquals("R12", r.signals().get(r.signals().size() - 1).id());
    }
}
