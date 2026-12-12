package com.yazilimdogrulama.analiz;

import java.util.List;

/** Analiz sonucu: reasons gerekçe metinleri, signals ise her kuralın kimliği ve puan katkısıdır. */
public record AnalysisResult(int score, RiskLevel level, List<String> reasons, List<Signal> signals) {}
