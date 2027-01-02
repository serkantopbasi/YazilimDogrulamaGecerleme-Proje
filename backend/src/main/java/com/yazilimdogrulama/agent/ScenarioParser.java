package com.yazilimdogrulama.agent;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/** LLM çıktısından senaryo listesi çıkarır; kod bloğu çitlerine ve geçersiz kayıtlara dayanıklıdır. */
public class ScenarioParser {

    private static final ObjectMapper JSON = new ObjectMapper();
    private static final Set<String> LEVELS = Set.of("DUSUK", "ORTA", "YUKSEK");

    /** Gereksinimlerdeki "- R1 Ad (+30)" satırları. */
    private static final Pattern RULE_LINE = Pattern.compile("(?m)^- (R\\d+) .*?\\(\\+(\\d+)\\)");

    /** Kural puanları gereksinim metninden okunur; uygulama kodundan değil, böylece beklenti bağımsız kalır. */
    public static Map<String, Integer> rulePoints(String requirements) {
        Map<String, Integer> points = new LinkedHashMap<>();
        var line = RULE_LINE.matcher(requirements);
        while (line.find()) points.put(line.group(1), Integer.parseInt(line.group(2)));
        return points;
    }

    public static List<Scenario> parse(String llmOutput) throws IOException {
        return parse(llmOutput, Map.of());
    }

    /**
     * Senaryoda "matchedRules" listesi varsa beklenen puan ve seviye bu listeden hesaplanır (model toplama hatası
     * yapabiliyor); liste yoksa veya bilinmeyen bir kural içeriyorsa modelin yazdığı değerler kullanılır.
     */
    public static List<Scenario> parse(String llmOutput, Map<String, Integer> rulePoints) throws IOException {
        String json = extractJson(llmOutput);
        JsonNode root = JSON.readTree(json);
        JsonNode array = root.isArray() ? root : root.path("scenarios");
        if (!array.isArray()) {
            throw new IOException("Yanitta 'scenarios' dizisi bulunamadi");
        }
        List<Scenario> out = new ArrayList<>();
        for (JsonNode n : array) {
            String input = n.path("input").asText("");
            String level = n.path("expectedLevel").asText("").toUpperCase();
            Integer computed = computedScore(n.path("matchedRules"), rulePoints);
            if (computed != null) level = levelFor(computed);
            if (input.isBlank() || !LEVELS.contains(level)) {
                continue; // gecersiz kaydi atla
            }
            Integer score = computed;
            if (score == null && n.hasNonNull("expectedScore") && n.get("expectedScore").canConvertToInt()) {
                score = n.get("expectedScore").asInt();
            }
            out.add(new Scenario(n.path("name").asText("senaryo-" + (out.size() + 1)), input, level, score));
        }
        return out;
    }

    /** İkinci hesap yanıtı: senaryo sırası -> puan. Bilinmeyen kural içeren kayıt atlanır. */
    static Map<Integer, Integer> parseReviews(String llmOutput, Map<String, Integer> rulePoints) throws IOException {
        Map<Integer, Integer> scores = new LinkedHashMap<>();
        for (JsonNode n : JSON.readTree(extractJson(llmOutput)).path("reviews")) {
            Integer score = computedScore(n.path("matchedRules"), rulePoints);
            if (score != null && n.path("index").canConvertToInt()) scores.put(n.path("index").asInt(), score);
        }
        return scores;
    }

    private static Integer computedScore(JsonNode matchedRules, Map<String, Integer> rulePoints) {
        if (!matchedRules.isArray() || rulePoints.isEmpty()) return null;
        Set<String> ids = new HashSet<>();
        matchedRules.forEach(id -> ids.add(id.asText().strip().toUpperCase(Locale.ROOT)));
        if (!rulePoints.keySet().containsAll(ids)) return null;
        return Math.min(100, ids.stream().mapToInt(rulePoints::get).sum());
    }

    /** Gereksinimlerdeki seviye eşikleri: 0-29 DUSUK, 30-59 ORTA, 60-100 YUKSEK. */
    private static String levelFor(int score) {
        return score >= 60 ? "YUKSEK" : score >= 30 ? "ORTA" : "DUSUK";
    }

    static String extractJson(String text) throws IOException {
        int start = firstIndexOf(text, '{', '[');
        int end = Math.max(text.lastIndexOf('}'), text.lastIndexOf(']'));
        if (start < 0 || end < start) {
            throw new IOException("Yanitta JSON bulunamadi");
        }
        return text.substring(start, end + 1);
    }

    private static int firstIndexOf(String s, char a, char b) {
        int i = s.indexOf(a), j = s.indexOf(b);
        if (i < 0) return j;
        if (j < 0) return i;
        return Math.min(i, j);
    }
}
