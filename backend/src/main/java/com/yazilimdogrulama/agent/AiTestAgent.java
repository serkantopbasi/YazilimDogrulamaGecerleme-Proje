package com.yazilimdogrulama.agent;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

/**
 * AI Agent: gereksinimleri okur, LLM ile test senaryoları üretir, canlı API'de çalıştırır,
 * başarısız olanları LLM ile analiz eder ve rapor üretir.
 */
public class AiTestAgent {

    static final String SYSTEM_PROMPT = """
            Sen bir yazilim test uzmanisin. Verilen gereksinimlere gore test senaryolari uretirsin.
            SADECE gecerli JSON dondur, baska aciklama yazma. Bicim:
            {"scenarios":[{"name":"kisa ad","input":"analiz edilecek metin","expectedLevel":"DUSUK|ORTA|YUKSEK","expectedScore":0}]}
            expectedScore'u gereksinimlerdeki puanlara gore dikkatlice hesapla.
            Normal, sinir deger, buyuk/kucuk harf, Turkce karakter, tekrar eden kelime ve zararsiz metin vakalarini kapsa.
            """;

    private final LlmClient llm;
    private final ScenarioRunner runner;

    public AiTestAgent(LlmClient llm, ScenarioRunner runner) {
        this.llm = llm;
        this.runner = runner;
    }

    public List<Scenario> generateScenarios(String requirements, int count) throws IOException, InterruptedException {
        String user = "Gereksinimler:\n" + requirements + "\n\nTam olarak " + count + " senaryo uret.";
        List<Scenario> scenarios = ScenarioParser.parse(llm.complete(SYSTEM_PROMPT, user));
        if (scenarios.isEmpty()) {
            throw new IOException("LLM gecerli senaryo uretmedi");
        }
        return scenarios;
    }

    public List<ScenarioResult> execute(List<Scenario> scenarios) throws IOException, InterruptedException {
        List<ScenarioResult> results = new java.util.ArrayList<>();
        for (Scenario s : scenarios) {
            results.add(runner.run(s));
        }
        return results;
    }

    /** Başarısız senaryolar için olası neden analizi ister. Hepsi geçtiyse LLM çağrılmaz. */
    public String analyzeFailures(String requirements, List<ScenarioResult> results)
            throws IOException, InterruptedException {
        List<ScenarioResult> failed = results.stream().filter(r -> !r.passed()).toList();
        if (failed.isEmpty()) {
            return "Tum senaryolar gecti.";
        }
        String details = failed.stream().map(r -> "- girdi: \"" + r.scenario().input() + "\" beklenen: "
                + r.scenario().expectedLevel() + "/" + r.scenario().expectedScore() + " gerceklesen: "
                + r.actualLevel() + "/" + r.actualScore() + " gerekceler: " + r.actualReasons())
                .collect(Collectors.joining("\n"));
        String user = "Gereksinimler:\n" + requirements + "\n\nBasarisiz senaryolar:\n" + details
                + "\n\nHer biri icin kisaca belirt: hata uygulamada mi, yoksa beklentinin yanlis uretilmesinde mi? "
                + "Turkce, kisa maddelerle yaz.";
        return llm.complete("Sen deneyimli bir yazilim test analistisin.", user);
    }
}
