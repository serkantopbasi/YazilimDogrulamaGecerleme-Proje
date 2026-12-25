package com.yazilimdogrulama.analiz;

import org.junit.jupiter.api.Tag;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

/** R5-R10 kuralları: pozitif, negatif, sınır değer, Türkçe karakter ve büyük/küçük harf davranışı. */
class YeniKurallarTest {

    private final RiskAnalyzer analyzer = RiskAnalyzer.withDefaultRules();

    private List<String> kimlikler(String metin) {
        return analyzer.analyze(metin).signals().stream().map(Signal::id).toList();
    }

    private boolean tetiklenir(String kuralId, String metin) {
        return kimlikler(metin).contains(kuralId);
    }

    @Test
    @DisplayName("En az 8 varsayılan kural vardır ve kimlikleri R1-R11'dir")
    @Tag("G-01")
    void varsayilanKuralSayisi() {
        String hepsi = "kazandınız banka bilgi hemen http://x.xyz http://bit.ly/a iban gönder kargo teslim edilemedi "
                + "kiralık kapora iş ilanı kayıt ücreti garantili kazanç http://garanti-giris.com";
        assertEquals(List.of("R1", "R2", "R3", "R4", "R5", "R6", "R7", "R8", "R9", "R10", "R11"), kimlikler(hepsi));
    }

    // ---- R5 IBAN / hesap numarası isteme ----

    @ParameterizedTest
    @ValueSource(strings = {
            "IBAN numaranızı gönderin",
            "iban bilginizi paylaşın",
            "Hesap numaranızı girin",
            "hesap no yazın lütfen"})
    @DisplayName("R5: IBAN veya hesap numarası istenirse tetiklenir (büyük harf IBAN dahil)")
    @Tag("R5")
    void r5Pozitif(String metin) {
        assertTrue(tetiklenir("R5", metin), metin);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "IBAN: TR33 0006 1005 1978 6457 8413 26",
            "Gönderi için teşekkürler",
            "hesabıma yatırdım"})
    @DisplayName("R5: IBAN'ı yalnızca paylaşan ya da istemeyen metinde tetiklenmez")
    @Tag("R5")
    void r5Negatif(String metin) {
        assertFalse(tetiklenir("R5", metin), metin);
    }

    @Test
    @DisplayName("R5: Türkçe büyük 'I' küçük harfte 'ı' olur, yine de IBAN yakalanır")
    @Tag("R5")
    @Tag("G-05")
    void r5TurkceBuyukI() {
        assertEquals(30, analyzer.analyze("IBAN GÖNDERİN").score());
    }

    // ---- R6 Sahte kargo ----

    @ParameterizedTest
    @ValueSource(strings = {
            "Kargonuz teslim edilemedi, adres bilgisi için http://kargo-takip.com",
            "PAKETİNİZ gümrükte, ek ücret ödeyin: www.paket-ode.com",
            "Kuryemiz adres güncelle talebi için https://kurye.example.com"})
    @DisplayName("R6: kargo kelimesi + sorun ifadesi + bağlantı birlikte varsa tetiklenir")
    @Tag("R6")
    void r6Pozitif(String metin) {
        assertTrue(tetiklenir("R6", metin), metin);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "Kargonuz teslim edilemedi, lütfen şubeyi arayın",
            "Kargonuz yarın gelecek http://kargo-takip.com",
            "Teslim edilemedi, adres güncelle http://x.com",
            "Kargo ücreti ödendi"})
    @DisplayName("R6: üç koşuldan biri eksikse tetiklenmez (sınır değer)")
    @Tag("R6")
    void r6Negatif(String metin) {
        assertFalse(tetiklenir("R6", metin), metin);
    }

    // ---- R7 Sahte kiralık / satılık ilan ----

    @ParameterizedTest
    @ValueSource(strings = {
            "Kiralık daire, kapora gönderin",
            "SATILIK araç, ön ödeme yapın",
            "kiralık ev depozito hemen havale",
            "KİRALIK DAİRE PEŞİN ÖDEME"})
    @DisplayName("R7: kiralık/satılık ilan + kapora/ön ödeme isteği tetiklenir")
    @Tag("R7")
    void r7Pozitif(String metin) {
        assertTrue(tetiklenir("R7", metin), metin);
    }

    @ParameterizedTest
    @ValueSource(strings = {"Kiralık daire, görmek için arayın", "Kapora yatırdım teşekkürler", "ön ödeme yaptım"})
    @DisplayName("R7: ilan ya da ödeme isteği tek başına tetiklemez")
    @Tag("R7")
    void r7Negatif(String metin) {
        assertFalse(tetiklenir("R7", metin), metin);
    }

    // ---- R8 Sahte iş ilanı ----

    @ParameterizedTest
    @ValueSource(strings = {
            "Evden çalışma fırsatı, günlük kazanç 2000 TL",
            "İş ilanı: kayıt ücreti 500 TL yatırın",
            "Part time işe alım, başlangıç ücreti gerekli",
            "EK GELİR İMKANI! Evrak ücreti ödeyin"})
    @DisplayName("R8: iş ilanı kalıbı + ücret/kapora isteği tetiklenir")
    @Tag("R8")
    void r8Pozitif(String metin) {
        assertTrue(tetiklenir("R8", metin), metin);
    }

    @ParameterizedTest
    @ValueSource(strings = {"İş ilanı: yazılım geliştirici aranıyor", "Kayıt ücreti iade edildi"})
    @DisplayName("R8: iş ilanı ya da ücret isteği tek başına tetiklemez")
    @Tag("R8")
    void r8Negatif(String metin) {
        assertFalse(tetiklenir("R8", metin), metin);
    }

    // ---- R9 Yatırım ve kolay para vaadi ----

    @ParameterizedTest
    @ValueSource(strings = {
            "Garantili kazanç sizi bekliyor",
            "GARANTİLİ GETİRİ!",
            "Paranızı katlayın",
            "Hemen yatırım yap",
            "kolay para kazanın",
            "Risksiz yatırım"})
    @DisplayName("R9: kolay para ve yatırım vaadi ifadeleri tetiklenir")
    @Tag("R9")
    void r9Pozitif(String metin) {
        assertTrue(tetiklenir("R9", metin), metin);
    }

    @ParameterizedTest
    @ValueSource(strings = {"Garanti belgesi ekte", "yarın yatırımcı toplantısı var", "Kazanç tablosu hazır"})
    @DisplayName("R9: benzer ama alakasız ifadeler tetiklemez")
    @Tag("R9")
    void r9Negatif(String metin) {
        assertFalse(tetiklenir("R9", metin), metin);
    }

    // ---- R10 Marka taklidi (ayrıntılı testler BrandImpersonationRuleTest içinde) ----

    @Test
    @DisplayName("R10: taklit alan adı +30 verir")
    @Tag("R10")
    void r10Puani() {
        AnalysisResult r = analyzer.analyze("Giriş yapın: http://paypa1.com/login");
        assertEquals(List.of(new Signal("R10", "Marka taklidi yapan alan adı", 30)), r.signals());
    }

    // ---- R11 Kısaltılmış bağlantı + acele ----

    @ParameterizedTest
    @ValueSource(strings = {
            "Hemen tıkla: https://bit.ly/abc123",
            "ACİL! http://tinyurl.com/x",
            "Hesabınız askıya alınacak https://cutt.ly/y",
            "24 SAAT içinde: www.t.co/z"})
    @DisplayName("R11: kısaltılmış bağlantı ve acele ifadesi birlikte olunca tetiklenir")
    @Tag("R11")
    void r11Pozitif(String metin) {
        assertTrue(tetiklenir("R11", metin), metin);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "Tıkla: https://bit.ly/abc123",
            "Hemen gel",
            "Hemen tıkla: https://www.turkiye.gov.tr/giris",
            "Hemen tıkla: http://x.xyz/odeme",
            "hemen bit.ly yaz"})
    @DisplayName("R11: yalnız kısaltma, yalnız acele, kısaltılmamış bağlantı ya da bağlantısız metinde tetiklenmez")
    @Tag("R11")
    void r11Negatif(String metin) {
        assertFalse(tetiklenir("R11", metin), metin);
    }

    @Test
    @DisplayName("Kısaltılmış bağlantı + acele: R3 + R4 + R11 = 60, sınırda YÜKSEK")
    void kisaltilmisBaglantiVeAceleYuksek() {
        AnalysisResult r = analyzer.analyze("Hesabınız kapanacak, hemen tıklayın: https://bit.ly/abc123");
        assertEquals(60, r.score());
        assertEquals(RiskLevel.YUKSEK, r.level());
        assertEquals(List.of("R3", "R4", "R11"), r.signals().stream().map(Signal::id).toList());
    }

    @Test
    @DisplayName("Kısaltılmış bağlantı acelesiz yalnızca R4 ile 25 puan, DÜŞÜK kalır")
    void kisaltilmisBaglantiAcelesizDusuk() {
        assertEquals(25, analyzer.analyze("Fotoğraflar: https://bit.ly/abc123").score());
    }

    // ---- Puan dengesi ----

    @ParameterizedTest(name = "[{index}] {0} -> {1}")
    @CsvSource({
            "IBAN gönderin,                                          30, ORTA",
            "Garantili kazanç,                                       30, ORTA",
            "Kiralık daire kapora,                                   25, DUSUK",
            "Kargonuz teslim edilemedi http://a.com,                 20, DUSUK",
            "hemen,                                                  15, DUSUK",
            "http://garanti-giris.com,                               30, ORTA"})
    @DisplayName("Tek başına zayıf işaret YÜKSEK risk vermez")
    @Tag("G-02")
    void tekIsaretYuksekOlmaz(String metin, int puan, RiskLevel seviye) {
        AnalysisResult r = analyzer.analyze(metin);
        assertEquals(puan, r.score());
        assertEquals(seviye, r.level());
    }

    @Test
    @DisplayName("Sahte kargo + şüpheli bağlantı + acele birleşince YÜKSEK risk (15+25+20=60, sınır)")
    void sahteKargoSinirdaYuksek() {
        AnalysisResult r = analyzer.analyze(
                "Kargonuz teslim edilemedi. Adres bilginizi hemen güncelleyin: http://kargo-takip.xyz/adres");
        assertEquals(60, r.score());
        assertEquals(RiskLevel.YUKSEK, r.level());
        assertEquals(List.of("R3", "R4", "R6"), r.signals().stream().map(Signal::id).toList());
    }

    @Test
    @DisplayName("Kargo + şüpheli bağlantı acelesiz ORTA kalır (45)")
    void sahteKargoAcelesizOrta() {
        AnalysisResult r = analyzer.analyze("Kargonuz teslim edilemedi: http://kargo-takip.xyz/adres");
        assertEquals(45, r.score());
        assertEquals(RiskLevel.ORTA, r.level());
    }

    @Test
    @DisplayName("Yatırım vaadi + IBAN isteme birleşince YÜKSEK risk (60)")
    void yatirimVeIbanYuksek() {
        AnalysisResult r = analyzer.analyze("Garantili kazanç fırsatı: yatırım yap, paranı ikiye katla. IBAN bilgini gönder.");
        assertEquals(60, r.score());
        assertEquals(RiskLevel.YUKSEK, r.level());
    }

    @Test
    @DisplayName("Mevcut örnek: paypal-giris.xyz R10 sayılmaz, puan 40 kalır")
    void eskiOrnekBozulmaz() {
        String metin = "Hesabınız askıya alınacak, hemen giriş yapın: http://paypal-giris.xyz/dogrula";

        assertEquals(40, analyzer.analyze(metin).score());
    }

    @Test
    @DisplayName("Tüm kurallar birlikte tetiklense de puan 100'ü aşmaz")
    @Tag("G-04")
    void tumKurallarYuzuAsmaz() {
        AnalysisResult r = analyzer.analyze(
                "kazandınız banka bilgi hemen http://garanti-giris.xyz iban gönder kargo teslim edilemedi "
                + "kiralık kapora iş ilanı kayıt ücreti garantili kazanç");
        assertEquals(100, r.score());
        assertEquals(RiskLevel.YUKSEK, r.level());
    }
}
