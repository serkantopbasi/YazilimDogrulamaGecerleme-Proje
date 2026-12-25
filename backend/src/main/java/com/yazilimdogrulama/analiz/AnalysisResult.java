package com.yazilimdogrulama.analiz;

import java.util.List;

/**
 * Analiz sonucu: reasons gerekçe metinleri, signals her kuralın kimliği ve puan katkısıdır.
 * highlights özgün metinde riskli ifadelerin yerini, links metinde bulunan bağlantıları verir.
 */
public record AnalysisResult(
        int score, RiskLevel level, List<String> reasons, List<Signal> signals,
        List<Highlight> highlights, List<String> links) {

    public AnalysisResult {
        reasons = List.copyOf(reasons);
        signals = List.copyOf(signals);
        highlights = List.copyOf(highlights);
        links = List.copyOf(links);
    }


    /** Puana yeni bir sinyal eklenmiş kopya (en fazla 100). */
    public AnalysisResult withSignal(Signal signal) {
        var newSignals = new java.util.ArrayList<>(signals);
        newSignals.add(signal);
        var newReasons = new java.util.ArrayList<>(reasons);
        newReasons.add(signal.reason());
        int newScore = Math.min(100, newSignals.stream().mapToInt(Signal::points).sum());
        return new AnalysisResult(newScore, RiskLevel.fromScore(newScore), newReasons, newSignals, highlights, links);
    }
}
