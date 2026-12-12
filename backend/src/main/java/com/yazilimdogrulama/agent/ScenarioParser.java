package com.yazilimdogrulama.agent;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** LLM çıktısından senaryo listesi çıkarır; kod bloğu çitlerine ve geçersiz kayıtlara dayanıklıdır. */
public class ScenarioParser {

    private static final ObjectMapper JSON = new ObjectMapper();
    private static final Set<String> LEVELS = Set.of("DUSUK", "ORTA", "YUKSEK");

    public static List<Scenario> parse(String llmOutput) throws IOException {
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
            if (input.isBlank() || !LEVELS.contains(level)) {
                continue; // gecersiz kaydi atla
            }
            Integer score = n.hasNonNull("expectedScore") && n.get("expectedScore").canConvertToInt()
                    ? n.get("expectedScore").asInt() : null;
            out.add(new Scenario(n.path("name").asText("senaryo-" + (out.size() + 1)), input, level, score));
        }
        return out;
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
