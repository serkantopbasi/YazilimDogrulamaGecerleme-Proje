package com.yazilimdogrulama.gecmis;

import org.junit.jupiter.api.Tag;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@Tag("G-26")
class HistoryCsvTest {

    @Test
    void bosGecmisYalnizcaBaslikSatiriUretir() {
        assertEquals("\uFEFFTarih;Puan;Seviye;Mesaj özeti\r\n", HistoryCsv.of(List.of()));
    }

    @Test
    void herKayitBirSatirOlur() {
        String csv = HistoryCsv.of(List.of(new HistoryEntry(1, "Ödül; hemen", 45, "ORTA", "2026-01-02T03:04:05Z")));

        assertEquals("\"2026-01-02T03:04:05Z\";45;\"ORTA\";\"Ödül; hemen\"", csv.split("\r\n")[1]);
    }

    @Test
    void tirnakIsaretiIkilenir() {
        assertEquals("\"de ki \"\"evet\"\"\"", HistoryCsv.cell("de ki \"evet\""));
    }

    @ParameterizedTest
    @ValueSource(strings = {"=1+1", "+90 555", "-2", "@SUM(A1)", "\tsekme"})
    @DisplayName("Güvenlik: formül gibi başlayan hücre etkisizleştirilir (CSV injection)")
    void formulEtkisizlestirilir(String deger) {
        assertEquals("\"'" + deger + "\"", HistoryCsv.cell(deger));
    }

    @Test
    void siradanMetneDokunulmaz() {
        assertEquals("\"merhaba = 1\"", HistoryCsv.cell("merhaba = 1"));
    }
}
