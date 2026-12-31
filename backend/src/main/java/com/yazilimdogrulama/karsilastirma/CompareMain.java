package com.yazilimdogrulama.karsilastirma;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.yazilimdogrulama.agent.GroqClient;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Elle çalıştırılır (GROQ_API_KEY gerekir): sınama kümesini LLM'e iki kez sınıflandırtır, ham etiketleri ve sitede
 * yayımlanan özeti yazar. Çalışma dizini backend/ olmalıdır.
 */
public final class CompareMain {

    private CompareMain() {
    }

    public static void main(String[] args) throws IOException, InterruptedException {
        List<Boolean> actual = new ArrayList<>();
        List<String> messages = new ArrayList<>();
        for (String line : Files.readAllLines(Path.of("src/test/resources/veri/sinama.tsv"))) {
            if (line.isBlank() || line.startsWith("#")) continue;
            String[] field = line.split("\t", 2);
            actual.add(field[0].equals("D"));
            messages.add(field[1]);
        }

        LlmClassifier classifier = new LlmClassifier(GroqClient.fromEnv());
        List<Boolean> first = classifier.classify(messages);
        List<Boolean> second = classifier.classify(messages);

        String model = System.getenv().getOrDefault("GROQ_MODEL", "openai/gpt-oss-120b");
        String date = LocalDate.now().toString();
        StringBuilder raw = new StringBuilder("# " + model + ", " + date
                + ". Her satir sinama.tsv'deki ayni siradaki mesaj: 1. kosu<TAB>2. kosu\n");
        int different = 0;
        for (int i = 0; i < messages.size(); i++) {
            raw.append(first.get(i) ? "D" : "G").append('\t').append(second.get(i) ? "D" : "G").append('\n');
            if (!first.get(i).equals(second.get(i))) different++;
        }
        Files.writeString(Path.of("src/test/resources/veri/yz-etiketleri.tsv"), raw.toString());

        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("model", model);
        summary.put("tarih", date);
        summary.put("kosu1", Counts.of(actual, first));
        summary.put("kosu2", Counts.of(actual, second));
        summary.put("farkliCevap", different);
        String json = new ObjectMapper().writerWithDefaultPrettyPrinter().writeValueAsString(summary);
        Files.writeString(Path.of("../frontend/src/data/llm.json"), json + "\n");
        System.out.println(json);
    }
}
