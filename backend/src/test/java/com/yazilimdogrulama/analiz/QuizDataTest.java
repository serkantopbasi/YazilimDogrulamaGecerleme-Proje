package com.yazilimdogrulama.analiz;

import org.junit.jupiter.api.Tag;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** "Test et" sayfasının soruları gerçek analiz motoruyla tutarlı mı? Arayüz verisi kurallardan kopamaz. */
@Tag("G-39")
class QuizDataTest {

    private static final Path QUIZ = Path.of("..", "frontend", "src", "data", "quiz.json");

    @Test
    @DisplayName("Her sorudaki kural kimlikleri analiz sonucuyla birebir aynıdır")
    void sorularAnalizMotoruylaTutarli() throws Exception {
        JsonNode sorular = new ObjectMapper().readTree(QUIZ.toFile());
        RiskAnalyzer analyzer = RiskAnalyzer.withDefaultRules();

        assertTrue(sorular.size() >= 8);
        for (JsonNode soru : sorular) {
            List<String> beklenen = new ArrayList<>();
            soru.get("rules").forEach(r -> beklenen.add(r.asText()));
            String metin = soru.get("text").asText();

            assertEquals(beklenen, analyzer.analyze(metin).signals().stream().map(Signal::id).toList(), metin);
        }
    }
}
