package com.yazilimdogrulama.analiz;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

/** Geçerleme ölçümünden sonra eklenen kurallar: R13-R16 ve R2'nin uyarı mesajı istisnası. */
class GecerlemeKurallariTest {

    private final RiskAnalyzer analyzer = RiskAnalyzer.withDefaultRules();

    private List<String> kurallar(String metin) {
        return analyzer.analyze(metin).signals().stream().map(Signal::id).toList();
    }

    @Tag("R13")
    @ParameterizedTest
    @ValueSource(strings = {"Parayı hemen yatırın", "Önce dosya masrafı ödenir", "Acele, 500 TL lazım"})
    void paraIsteme(String metin) {
        assertTrue(kurallar(metin).contains("R13"), metin);
    }

    @Tag("R13")
    @ParameterizedTest
    @ValueSource(strings = {"Aidatı hesaba yatırabilirsiniz", "Yatırım semineri cuma günü"})
    void paraIstemeyen(String metin) {
        assertFalse(kurallar(metin).contains("R13"), metin);
    }

    @Tag("R14")
    @Test
    void tehditTekBasinaDusukBaglantiylaOrta() {
        assertEquals(20, analyzer.analyze("Elektriğiniz kesilecek").score());
        assertEquals(RiskLevel.ORTA, analyzer.analyze("Elektriğiniz kesilecek: http://a.xyz").level());
    }

    @Tag("R15")
    @ParameterizedTest
    @ValueSource(strings = {"Gelen kodu bize iletin", "6 haneli numarayı okuyun"})
    void kodIsteme(String metin) {
        assertEquals(List.of("R15"), kurallar(metin));
    }

    @Tag("R15")
    @Test
    void kodGonderenMesajKodIstemiyor() {
        assertFalse(kurallar("Onay kodunuz 1234, kimseye söylemeyin").contains("R15"));
    }

    @Tag("R16")
    @ParameterizedTest
    @CsvSource({
            "http://ptt-kargo-odeme.com,  true",
            "sgk-sorgu.net,               true",
            "http://kargoodeme.com,       false",
            "http://proje-notlari.com,    false",
            "http://garanti-giris.com,    false"})
    void islemSozcukluAlanAdi(String metin, boolean eslesir) {
        assertEquals(eslesir, kurallar(metin).contains("R16"), metin);
    }

    @Tag("R12")
    @Tag("R16")
    @Test
    void islemSozcukluHedefSuphelidir() {
        assertTrue(RiskAnalyzer.isRiskyAddress("https://kart-onay.com/x"));
    }

    @Tag("R2")
    @Test
    void uyariMesajiKartKuraliniSusturur() {
        assertEquals(List.of(), kurallar("Doğrulama kodu: 1234. Kimseyle paylaşmayın."));
        assertTrue(analyzer.analyze("Doğrulama kodu: 1234. Kimseyle paylaşmayın.").highlights().isEmpty());
    }

    @Tag("R2")
    @Test
    void baglantiVarsaUyariCumlesiSusturamaz() {
        assertTrue(kurallar("Kimseyle paylaşmayın, şifrenizi http://a.com adresine girin").contains("R2"));
    }

    @Tag("R9")
    @ParameterizedTest
    @ValueSource(strings = {"Günde 2000 TL kazanabilirsiniz", "Paranız üç katına çıkar", "Aylık sabit gelir"})
    void genisletilmisKazancVaadi(String metin) {
        assertTrue(kurallar(metin).contains("R9"), metin);
    }
}
