package com.yazilimdogrulama.analiz;

import java.util.List;

public record AnalysisResult(int score, RiskLevel level, List<String> reasons) {}
