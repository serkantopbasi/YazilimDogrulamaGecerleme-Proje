package com.yazilimdogrulama.analiz;

import org.junit.jupiter.api.Tag;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.junit.jupiter.api.Test;

class RiskAnalyzerTest {

    private final RiskAnalyzer analyzer = RiskAnalyzer.withDefaultRules();

    @Test
    void zararsizMetinDusukRisk() {
        AnalysisResult r = analyzer.analyze("Yarin saat 5'te toplantimiz var, gorusuruz.");
        assertEquals(0, r.score());
        assertEquals(RiskLevel.DUSUK, r.level());
        assertTrue(r.reasons().isEmpty());
    }

    @Test
    void oduIVeBankaBilgisiYuksekRisk() {
        AnalysisResult r = analyzer.analyze(
                "Tebrikler! 50.000 TL kazandınız. Ödülünüzü almak için hemen bağlantıya tıklayın ve banka bilgilerinizi girin.");
        assertEquals(80, r.score());
        assertEquals(RiskLevel.YUKSEK, r.level());
        assertEquals(3, r.reasons().size());
    }

    @Test
    @Tag("G-05")
    void buyukHarfVeTurkceKarakterlerdeAyniSonuc() {
        assertEquals(analyzer.analyze("KAZANDINIZ").score(), analyzer.analyze("kazandınız").score());
        // Turkce buyuk I/İ: "ACİL" -> "acil"
        assertEquals(15, analyzer.analyze("ACİL").score());
    }

    @Test
    @Tag("G-04")
    void puanYuzuAsmaz() {
        AnalysisResult r = analyzer.analyze(
                "Ödül kazandınız, hemen banka bilgi girin: http://x.xyz");
        assertEquals(100, r.score());
        assertEquals(RiskLevel.YUKSEK, r.level());
    }

    @Test
    @Tag("G-03")
    void ayniKuralBirdenFazlaKezGecseBirKezSayilir() {
        assertEquals(15, analyzer.analyze("hemen hemen acil acil").score());
    }

    @Test
    void ozelKuralListesiKullanilabilir() {
        RiskAnalyzer custom = new RiskAnalyzer(List.of(new KeywordRule("T1", 40, "Test", List.of("abc"))));
        assertEquals(RiskLevel.ORTA, custom.analyze("xabcx").level());
    }

    @Test
    @Tag("G-18")
    void sinyallerKuralKimligiGerekceVePuaniIcerir() {
        AnalysisResult r = analyzer.analyze("Ödül kazandınız, hemen girin");
        assertEquals(List.of(new Signal("R1", "Ödül kazandığınız iddiası", 30),
                new Signal("R3", "Acele ettirme", 15)), r.signals());
        assertEquals(r.score(), r.signals().stream().mapToInt(Signal::points).sum());
    }

    @Test
    @Tag("G-19")
    void bosVeNullMetinHataFirlatir() {
        assertThrows(IllegalArgumentException.class, () -> analyzer.analyze(null));
        assertThrows(IllegalArgumentException.class, () -> analyzer.analyze("   "));
    }
}
