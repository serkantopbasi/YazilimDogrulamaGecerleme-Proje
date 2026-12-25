package com.yazilimdogrulama.analiz;

import org.junit.jupiter.api.Tag;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.api.Test;

@Tag("G-17")
class RiskLevelTest {

    @ParameterizedTest
    @CsvSource({"0,DUSUK", "29,DUSUK", "30,ORTA", "59,ORTA", "60,YUKSEK", "100,YUKSEK"})
    void sinirDegerlerDogruSeviyeVerir(int score, RiskLevel expected) {
        assertEquals(expected, RiskLevel.fromScore(score));
    }

    @Test
    void aralikDisiPuanHataFirlatir() {
        assertThrows(IllegalArgumentException.class, () -> RiskLevel.fromScore(-1));
        assertThrows(IllegalArgumentException.class, () -> RiskLevel.fromScore(101));
    }
}
