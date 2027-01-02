package com.yazilimdogrulama.agent;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * AI Agent: gereksinimleri okur, LLM ile test senaryoları üretir, canlı API'de çalıştırır,
 * başarısız olanları LLM ile analiz eder ve rapor üretir.
 */
public class AiTestAgent {

    static final String SYSTEM_PROMPT = """
            Sen bir yazilim test uzmanisin. Verilen gereksinimlere gore test senaryolari uretirsin.
            SADECE gecerli JSON dondur, baska aciklama yazma. Bicim:
            {"scenarios":[{"name":"kisa ad","input":"analiz edilecek metin","matchedRules":["R1","R3"],\
            "expectedLevel":"DUSUK|ORTA|YUKSEK","expectedScore":0}]}
            matchedRules: input metninde eslesen TUM kurallar; hicbiri eslesmiyorsa []. Once input'u yaz, sonra her
            kuralin anahtar ifadelerini metinde harfi harfine ara (ornek: "hemen" gecen her metin R3'e de uyar).
            Ifade birebir gecmiyorsa kurali yazma. Puan ve seviye matchedRules listesinden hesaplanir.
            Normal, sinir deger, buyuk/kucuk harf, Turkce karakter, tekrar eden kelime ve zararsiz metin vakalarini kapsa.
            """;

    /** Hata analizinde ayrıntı ve günlüğün en fazla uzunluğu (karakter). */
    static final int MAX_SECTION_CHARS = 2500;

    /** Okunamayan veya boş senaryo yanıtı için toplam deneme sayısı. */
    static final int SCENARIO_ATTEMPTS = 4;

    private final LlmClient llm;
    private final ScenarioRunner runner;

    public AiTestAgent(LlmClient llm, ScenarioRunner runner) {
        this.llm = llm;
        this.runner = runner;
    }

    public List<Scenario> generateScenarios(String requirements, int count) throws IOException, InterruptedException {
        String user = "Gereksinimler:\n" + ruleSections(requirements) + "\n\nTam olarak " + count + " senaryo uret.";
        Map<String, Integer> rulePoints = ScenarioParser.rulePoints(requirements);
        // Model ara sira yarim veya bozuk JSON donduruyor; pipeline'i kirmadan yeniden istenir.
        for (int attempt = 1; attempt < SCENARIO_ATTEMPTS; attempt++) {
            try {
                return requestScenarios(user, rulePoints);
            } catch (UnusableAnswerException e) {
                System.out.println("LLM yaniti kullanilamadi, yeniden denenecek: " + e.getMessage());
            }
        }
        return requestScenarios(user, rulePoints);
    }

    /** Ag hatalari oldugu gibi firlatilir; yalnizca okunamayan veya bos yanit UnusableAnswerException olur. */
    private List<Scenario> requestScenarios(String user, Map<String, Integer> rulePoints)
            throws IOException, InterruptedException {
        String answer = llm.complete(SYSTEM_PROMPT, user);
        List<Scenario> scenarios;
        try {
            scenarios = ScenarioParser.parse(answer, rulePoints);
        } catch (IOException e) {
            throw new UnusableAnswerException(e.getMessage());
        }
        if (scenarios.isEmpty()) {
            throw new UnusableAnswerException("LLM gecerli senaryo uretmedi");
        }
        return scenarios;
    }

    private static final class UnusableAnswerException extends IOException {
        UnusableAnswerException(String message) {
            super(message);
        }
    }

    /**
     * LLM'e yalnızca analiz motorunun kuralları ve seviye eşikleri gönderilir: dosyanın tamamı tek istekte Groq'un
     * dakikalık token sınırını aşıyor. Bu başlıklar yoksa metin olduğu gibi kullanılır.
     */
    static String ruleSections(String requirements) {
        String picked = Arrays.stream(requirements.split("(?m)^(?=## )"))
                .filter(part -> part.startsWith("## Kurallar") || part.startsWith("## Seviyeler"))
                .collect(Collectors.joining());
        return picked.isEmpty() ? requirements : picked.strip();
    }

    private static String clip(String text) {
        return text.length() <= MAX_SECTION_CHARS ? text : text.substring(0, MAX_SECTION_CHARS) + "\n(kisaltildi)";
    }

    public List<ScenarioResult> execute(List<Scenario> scenarios) throws IOException, InterruptedException {
        List<ScenarioResult> results = new java.util.ArrayList<>();
        for (Scenario s : scenarios) {
            results.add(runner.run(s));
        }
        return results;
    }

    static final String REVIEW_PROMPT = """
            Sen titiz bir test denetcisisin. Her girdi icin gereksinimlerdeki hangi kurallarin eslestigini bastan bul.
            Anahtar ifadeleri metinde harfi harfine ara; benzer sozcuk veya ayni anlam eslesme degildir.
            SADECE gecerli JSON dondur: {"reviews":[{"index":1,"matchedRules":["R1"]}]}
            """;

    /**
     * Kalan her senaryonun beklentisi modele ikinci kez, uygulamanın ne döndürdüğü gösterilmeden hesaplatılır.
     * İkinci hesap uygulamanın puanıyla aynıysa ilk beklenti yanlış üretilmiştir; değilse senaryo kalmış sayılır.
     * Yanıt alınamaz veya okunamazsa sonuçlar değişmez.
     */
    public List<ScenarioResult> reviewFailures(String requirements, List<ScenarioResult> results)
            throws IOException, InterruptedException {
        Map<String, Integer> rulePoints = ScenarioParser.rulePoints(requirements);
        if (rulePoints.isEmpty() || results.stream().allMatch(ScenarioResult::passed)) return results;
        StringBuilder inputs = new StringBuilder();
        for (int i = 0; i < results.size(); i++) {
            if (!results.get(i).passed()) {
                inputs.append(i + 1).append(": \"").append(results.get(i).scenario().input()).append("\"\n");
            }
        }
        Map<Integer, Integer> scores = ScenarioParser.parseReviews(llm.complete(REVIEW_PROMPT,
                "Gereksinimler:\n" + ruleSections(requirements) + "\n\nGirdiler:\n" + clip(inputs.toString())),
                rulePoints);
        List<ScenarioResult> reviewed = new java.util.ArrayList<>(results);
        for (int i = 0; i < reviewed.size(); i++) {
            ScenarioResult r = reviewed.get(i);
            Integer second = scores.get(i + 1);
            if (!r.passed() && second != null && second == r.actualScore()) {
                reviewed.set(i, r.asWrongExpectation());
            }
        }
        return reviewed;
    }

    /** Başarısız senaryolar için olası neden analizi ister. Hepsi geçtiyse LLM çağrılmaz. */
    public String analyzeFailures(String requirements, List<ScenarioResult> results)
            throws IOException, InterruptedException {
        return analyzeFailures(requirements, results, List.of());
    }

    /** Aynı analiz; çalıştırma günlüğü (istek/yanıt/süre satırları) de LLM'e bağlam olarak verilir. */
    public String analyzeFailures(String requirements, List<ScenarioResult> results, List<String> executionLog)
            throws IOException, InterruptedException {
        List<ScenarioResult> failed = results.stream().filter(ScenarioResult::failed).toList();
        if (failed.isEmpty()) {
            return "Tum senaryolar gecti.";
        }
        String details = failed.stream().map(r -> "- girdi: \"" + r.scenario().input() + "\" beklenen: "
                + r.scenario().expectedLevel() + "/" + r.scenario().expectedScore() + " gerceklesen: "
                + r.actualLevel() + "/" + r.actualScore() + " gerekceler: " + r.actualReasons())
                .collect(Collectors.joining("\n"));
        String logText = executionLog.isEmpty() ? ""
                : "\n\nCalistirma gunlugu:\n" + clip(String.join("\n", executionLog));
        String user = "Gereksinimler:\n" + ruleSections(requirements) + "\n\nBasarisiz senaryolar:\n"
                + clip(details) + logText
                + "\n\nHer biri icin kisaca belirt: hata uygulamada mi, yoksa beklentinin yanlis uretilmesinde mi? "
                + "Turkce, kisa maddelerle yaz.";
        return llm.complete("Sen deneyimli bir yazilim test analistisin.", user);
    }

    /**
     * Test envanterini (kural başına test girdileri) gereksinimlerle karşılaştırıp eksik durumları önerir.
     * Öneriler rapora yazılır; çıktıyı doğrulamaz, bu yüzden yalnızca bilgi amaçlıdır.
     */
    public String suggestMissingTests(String requirements, String inventory) throws IOException, InterruptedException {
        if (inventory == null || inventory.isBlank()) {
            return "Test kaynagi bulunamadi, oneri uretilmedi.";
        }
        String user = "Gereksinimler:\n" + ruleSections(requirements)
                + "\n\nMevcut testlerin envanteri (kural basina tum test girdisi sayisi ve birkac ornek):\n" + inventory
                + "\nGereksinimlerde olup bu envantere gore sinanmamis durumlari bul (sinir deger, istisna, anahtar ifade "
                + "bileseni, yanlis alarm riski). Envanterde sayisi sifirdan buyuk bir kurala \"test yok\" deme; ornekler "
                + "yalnizca bir kismidir. Emin olmadigin maddeyi yazma. En fazla 6 madde; her madde icin kural kimligi, "
                + "ornek girdi ve beklenen sonuc. Turkce, kisa maddeler.";
        return llm.complete("Sen deneyimli bir yazilim test danismanisin.", user);
    }
}
