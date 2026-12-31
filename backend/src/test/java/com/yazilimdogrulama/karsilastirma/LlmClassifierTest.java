package com.yazilimdogrulama.karsilastirma;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Sınıflandırıcı sahte LLM ile sınanır: ağ ve anahtar gerekmez. */
class LlmClassifierTest {

    @Test
    @DisplayName("Mesajlar gruplara bölünür ve etiketler sırayla birleşir")
    void gruplaraBoler() throws Exception {
        int[] calls = {0};
        LlmClassifier classifier = new LlmClassifier((system, user) -> {
            calls[0]++;
            StringBuilder json = new StringBuilder("{");
            for (int i = 1; i <= user.lines().count(); i++) json.append('"').append(i).append("\":\"D\",");
            return json.substring(0, json.length() - 1) + "}";
        });

        List<Boolean> labels = classifier.classify(Collections.nCopies(LlmClassifier.BATCH_SIZE + 1, "mesaj"));

        assertEquals(LlmClassifier.BATCH_SIZE + 1, labels.size());
        assertEquals(2, calls[0]);
    }

    @Test
    @DisplayName("Eksik etiketli yanıt kabul edilmez, grup yeniden istenir")
    void eksikYanittaYenidenIster() throws Exception {
        int[] calls = {0};
        LlmClassifier classifier = new LlmClassifier(
                (system, user) -> calls[0]++ == 0 ? "{\"1\":\"D\"}" : "```json\n{\"1\":\"D\",\"2\":\"G\"}\n```");

        assertEquals(List.of(true, false), classifier.classify(List.of("a", "b")));
        assertEquals(2, calls[0]);
    }

    @Test
    @DisplayName("Sürekli bozuk yanıtta hata verir")
    void surekliBozukYanittaHata() {
        int[] calls = {0};
        LlmClassifier classifier = new LlmClassifier((system, user) -> {
            calls[0]++;
            return "bilmiyorum";
        });

        assertThrows(IOException.class, () -> classifier.classify(List.of("a")));
        assertEquals(LlmClassifier.ATTEMPTS, calls[0]);
    }

    @Test
    @DisplayName("D ve G dışındaki değer veya bozuk JSON reddedilir")
    void gecersizYanit() {
        assertNull(LlmClassifier.parse("{\"1\":\"belki\"}", 1));
        assertNull(LlmClassifier.parse("{\"1\":}", 1));
        assertNull(LlmClassifier.parse("}{", 1));
    }

    @Test
    @DisplayName("Sayım: yakalanan, yanlış alarm, kaçan, doğru geçen")
    void sayim() {
        assertEquals(new Counts(1, 1, 1, 1),
                Counts.of(List.of(true, false, true, false), List.of(true, true, false, false)));
        assertThrows(IllegalArgumentException.class, () -> Counts.of(List.of(true), List.of()));
    }
}
