package com.yazilimdogrulama.agent;

import com.yazilimdogrulama.analiz.RiskAnalyzer;
import com.yazilimdogrulama.analiz.Signal;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * Test kodundaki tüm metin değişmezlerini analiz motorundan geçirip "hangi kural kaç test girdisiyle tetikleniyor"
 * özetini çıkarır. Test dosyaları LLM'e sığmadığı için kesmek yerine bu özet verilir; böylece model var olan bir testi
 * görmediği için "eksik" demez.
 */
public final class TestInventory {

    private static final Pattern LITERAL = Pattern.compile("\"((?:[^\"\\\\\\n]|\\\\.)*)\"");
    private static final int EXAMPLES_PER_RULE = 4;
    private static final int EXAMPLE_CHARS = 60;

    private TestInventory() {
    }

    /** Klasör yoksa veya metin içermiyorsa boş döner. */
    public static String summarize(Path testDir) throws IOException {
        if (!Files.isDirectory(testDir)) return "";
        Set<String> inputs = new LinkedHashSet<>();
        List<Path> files;
        try (Stream<Path> s = Files.walk(testDir)) {
            files = s.filter(p -> p.toString().endsWith(".java")).sorted().toList();
        }
        for (Path file : files) {
            var literal = LITERAL.matcher(Files.readString(file));
            while (literal.find()) inputs.add(literal.group(1));
        }

        RiskAnalyzer analyzer = RiskAnalyzer.withDefaultRules();
        Map<String, List<String>> byRule = new LinkedHashMap<>();
        analyzer.ruleIds().forEach(id -> byRule.put(id, new ArrayList<>()));
        for (String input : inputs) {
            // Motor boş veya çok uzun metni reddeder; bunlar kural girdisi değildir.
            if (input.isBlank() || input.length() > RiskAnalyzer.MAX_TEXT_LENGTH) continue;
            for (Signal signal : analyzer.analyze(input).signals()) {
                byRule.computeIfAbsent(signal.id(), id -> new ArrayList<>()).add(input);
            }
        }
        if (byRule.values().stream().allMatch(List::isEmpty)) return "";

        StringBuilder sb = new StringBuilder();
        byRule.forEach((id, matched) -> {
            sb.append(id).append(": ").append(matched.size()).append(" test girdisi");
            matched.stream().limit(EXAMPLES_PER_RULE).forEach(m -> sb.append(" | ")
                    .append(m.length() <= EXAMPLE_CHARS ? m : m.substring(0, EXAMPLE_CHARS) + "..."));
            sb.append('\n');
        });
        return sb.toString();
    }
}
