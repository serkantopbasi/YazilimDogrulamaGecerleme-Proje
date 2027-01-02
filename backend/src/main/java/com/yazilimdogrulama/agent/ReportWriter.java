package com.yazilimdogrulama.agent;

import java.util.List;

/** Sonuçları Markdown rapora çevirir. */
public class ReportWriter {

    public static String toMarkdown(List<ScenarioResult> results, String analysis) {
        return toMarkdown(results, analysis, null);
    }

    public static String toMarkdown(List<ScenarioResult> results, String analysis, String missingTests) {
        return toMarkdown(results, analysis, missingTests, null);
    }

    /** Rapor: senaryo sonuçları, beklenmedik davranış taraması, eksik test önerileri, hata nedeni analizi. */
    public static String toMarkdown(List<ScenarioResult> results, String analysis, String missingTests,
            AnomalyProbe.Report probe) {
        long passed = results.stream().filter(ScenarioResult::passed).count();
        long wrong = results.stream().filter(ScenarioResult::wrongExpectation).count();
        StringBuilder sb = new StringBuilder();
        sb.append("# AI Agent Test Raporu\n\n");
        sb.append("## Senaryo Sonuclari\n\n");
        sb.append("Toplam: ").append(results.size()).append(" | Gecen: ").append(passed)
                .append(" | Kalan: ").append(results.size() - passed - wrong)
                .append(" | Yanlis beklenti: ").append(wrong).append("\n\n");
        sb.append("| # | Senaryo | Girdi | Beklenen | Gerceklesen | Sonuc |\n|---|---|---|---|---|---|\n");
        int i = 1;
        for (ScenarioResult r : results) {
            String expected = r.scenario().expectedLevel()
                    + (r.scenario().expectedScore() != null ? " (" + r.scenario().expectedScore() + ")" : "");
            sb.append("| ").append(i++).append(" | ").append(escape(r.scenario().name())).append(" | ")
                    .append(escape(r.scenario().input())).append(" | ")
                    .append(expected).append(" | ").append(r.actualLevel()).append(" (").append(r.actualScore())
                    .append(") | ").append(outcome(r)).append(" |\n");
        }
        if (probe != null) {
            sb.append("\n## Beklenmedik Davranis Taramasi\n\n").append(probe.checks()).append(" denetim, ")
                    .append(probe.findings().size()).append(" aykirilik.\n");
            probe.findings().forEach(f -> sb.append("- ").append(escape(f)).append('\n'));
        }
        sb.append("\n## Eksik Test Onerileri\n\n")
                .append(missingTests == null || missingTests.isBlank() ? "Oneri uretilmedi." : missingTests.trim())
                .append("\n");
        if (analysis != null && !analysis.isBlank()) {
            sb.append("\n## Hata Nedeni Analizi\n\n").append(analysis.trim()).append("\n");
        }
        return sb.toString();
    }

    private static String outcome(ScenarioResult r) {
        if (r.passed()) return "GECTI";
        return r.wrongExpectation() ? "BEKLENTI YANLIS" : "KALDI";
    }

    private static String escape(String s) {
        return s.replace("|", "\\|").replace("\n", " ");
    }
}
