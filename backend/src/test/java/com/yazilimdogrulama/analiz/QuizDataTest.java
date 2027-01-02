package com.yazilimdogrulama.analiz;

import org.junit.jupiter.api.Tag;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** "Test et" sayfasının soruları gerçek analiz motoruyla tutarlı mı? Arayüz verisi kurallardan kopamaz. */
@Tag("G-39")
class QuizDataTest {

    private static final Path QUIZ = Path.of("..", "frontend", "src", "data", "quiz.json");

    @Test
    @DisplayName("Üç seviyede 20'şer benzersiz soru vardır ve her seviyede iki cevap türü de bulunur")
    void ucSeviyedeYirmiserSoru() throws Exception {
        JsonNode seviyeler = new ObjectMapper().readTree(QUIZ.toFile());
        Set<String> metinler = new HashSet<>();

        for (String seviye : List.of("kolay", "orta", "zor")) {
            JsonNode sorular = seviyeler.path(seviye);
            assertEquals(20, sorular.size(), seviye);
            Set<Boolean> cevaplar = new HashSet<>();
            for (JsonNode soru : sorular) {
                metinler.add(soru.get("text").asText());
                cevaplar.add(soru.get("scam").asBoolean());
            }
            assertEquals(2, cevaplar.size(), seviye);
        }
        assertEquals(60, metinler.size());
    }

    @Test
    @DisplayName("Her sorudaki kural kimlikleri analiz sonucuyla birebir aynıdır")
    void sorularAnalizMotoruylaTutarli() throws Exception {
        JsonNode seviyeler = new ObjectMapper().readTree(QUIZ.toFile());
        RiskAnalyzer analyzer = RiskAnalyzer.withDefaultRules();

        for (JsonNode sorular : seviyeler) {
            for (JsonNode soru : sorular) {
                List<String> beklenen = new ArrayList<>();
                soru.get("rules").forEach(r -> beklenen.add(r.asText()));
                String metin = soru.get("text").asText();

                assertEquals(beklenen, analyzer.analyze(metin).signals().stream().map(Signal::id).toList(), metin);
            }
        }
    }
}
