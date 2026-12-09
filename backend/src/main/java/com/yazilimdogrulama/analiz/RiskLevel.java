package com.yazilimdogrulama.analiz;

/** Risk puanına göre seviye: 0-29 DUSUK, 30-59 ORTA, 60-100 YUKSEK. */
public enum RiskLevel {
    DUSUK, ORTA, YUKSEK;

    public static RiskLevel fromScore(int score) {
        if (score < 0 || score > 100) {
            throw new IllegalArgumentException("Puan 0-100 arasinda olmali: " + score);
        }
        if (score >= 60) return YUKSEK;
        if (score >= 30) return ORTA;
        return DUSUK;
    }
}
