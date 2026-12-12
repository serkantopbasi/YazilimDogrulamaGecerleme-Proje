package com.yazilimdogrulama.analiz;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Kural tabanlı risk analizi. Aynı girdi her zaman aynı sonucu verir. */
public class RiskAnalyzer {

    private static final Locale TR = Locale.forLanguageTag("tr");

    private final List<Rule> rules;

    public RiskAnalyzer(List<Rule> rules) {
        this.rules = List.copyOf(rules);
    }

    public static RiskAnalyzer withDefaultRules() {
        return new RiskAnalyzer(List.of(
                new KeywordRule("R1", 30, "Ödül kazandığınız iddiası",
                        List.of("kazandınız", "ödül", "çekiliş", "hediye")),
                new KeywordRule("R2", 35, "Banka veya kart bilgisi isteme",
                        List.of("banka bilgi", "kart numara", "kart bilgi", "şifreniz", "cvv", "doğrulama kodu", "tc kimlik")),
                new KeywordRule("R3", 15, "Acele ettirme",
                        List.of("hemen", "acil", "son dakika", "askıya", "24 saat")),
                new SuspiciousLinkRule()));
    }

    public AnalysisResult analyze(String text) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Metin bos olamaz");
        }
        String normalized = text.toLowerCase(TR);
        int total = 0;
        List<String> reasons = new ArrayList<>();
        List<Signal> signals = new ArrayList<>();
        for (Rule rule : rules) {
            if (rule.matches(normalized)) {
                total += rule.points();
                reasons.add(rule.reason());
                signals.add(new Signal(rule.id(), rule.reason(), rule.points()));
            }
        }
        int score = Math.min(total, 100);
        return new AnalysisResult(score, RiskLevel.fromScore(score), reasons, signals);
    }
}
