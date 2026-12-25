package com.yazilimdogrulama;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * İzlenebilirlik: gereksinimlerdeki her kimlik en az bir testte {@code @Tag} olarak geçmeli ve her etiket gerçek bir
 * gereksinime ait olmalı. docs/izlenebilirlik.md bu eşlemeden üretilir; eskiyse test kırılır.
 * Güncelleme: {@code mvn test -Dtraceability.update=true}
 */
class IzlenebilirlikTest {

    private static final Path REQUIREMENTS = Path.of("..", "docs", "gereksinimler.md");
    private static final Path MATRIX = Path.of("..", "docs", "izlenebilirlik.md");
    private static final Path TESTS = Path.of("src", "test", "java");

    /** "- R1 Ad" satırları ile satır içindeki [G-05] / [R12] kimlikleri. */
    private static final Pattern ID = Pattern.compile("^- (R\\d+) |\\[(G-\\d+|R\\d+)\\]");
    private static final Pattern TAG = Pattern.compile("^\\s*@Tag\\(\"((?:G-|R)\\d+)\"\\)");
    private static final Pattern DECLARATION =
            Pattern.compile("^\\s*(?:public |private |static )*(class|void)\\s+(\\w+)");

    private static Map<String, String> requirements() throws IOException {
        Map<String, String> found = new LinkedHashMap<>();
        for (String line : Files.readAllLines(REQUIREMENTS)) {
            var m = ID.matcher(line);
            while (m.find()) {
                String id = m.group(1) != null ? m.group(1) : m.group(2);
                String text = line.replaceFirst("^- ", "").replaceAll("\\[(G-\\d+|R\\d+)\\]", "")
                        .replaceFirst("^\\s*R\\d+ ", "").replace("|", "/").strip();
                found.put(id, text.length() <= 70 ? text : text.substring(0, 70).strip() + "…");
            }
        }
        return found;
    }

    /** Gereksinim kimliği -> test seviyesi -> "Sınıf.yöntem" listesi. */
    private static Map<String, Map<String, TreeSet<String>>> tags() throws IOException {
        Map<String, Map<String, TreeSet<String>>> found = new LinkedHashMap<>();
        List<Path> files;
        try (Stream<Path> walk = Files.walk(TESTS)) {
            files = walk.filter(p -> p.toString().endsWith(".java")).sorted().toList();
        }
        for (Path file : files) {
            String type = file.getFileName().toString().replace(".java", "");
            String level = type.endsWith("E2EIT") ? "E2E" : type.endsWith("IT") ? "Integration" : "Unit";
            List<String> pending = new ArrayList<>();
            for (String line : Files.readAllLines(file)) {
                var tag = TAG.matcher(line);
                if (tag.find()) pending.add(tag.group(1));
                var declaration = DECLARATION.matcher(line);
                if (pending.isEmpty() || !declaration.find()) continue;
                String name = declaration.group(1).equals("class") ? type : type + "." + declaration.group(2);
                for (String id : pending) {
                    found.computeIfAbsent(id, k -> new LinkedHashMap<>())
                            .computeIfAbsent(level, k -> new TreeSet<>()).add(name);
                }
                pending.clear();
            }
        }
        return found;
    }

    private static String matrix(Map<String, String> requirements, Map<String, Map<String, TreeSet<String>>> tags) {
        StringBuilder md = new StringBuilder("# İzlenebilirlik matrisi\n\n")
                .append("Bu dosya testlerdeki `@Tag` etiketlerinden üretilir, elle düzenlenmez: ")
                .append("`mvn test -Dtraceability.update=true`.\n\n")
                .append("| Kimlik | Gereksinim | Unit | Integration | E2E |\n|---|---|---|---|---|\n");
        requirements.forEach((id, text) -> {
            md.append("| ").append(id).append(" | ").append(text).append(" |");
            for (String level : List.of("Unit", "Integration", "E2E")) {
                var names = tags.getOrDefault(id, Map.of()).get(level);
                md.append(' ').append(names == null ? "-" : String.join("<br>", names)).append(" |");
            }
            md.append('\n');
        });
        return md.toString();
    }

    @Test
    @DisplayName("Her gereksinimin en az bir testi vardır")
    void testsizGereksinimYok() throws IOException {
        var missing = new ArrayList<>(requirements().keySet());
        missing.removeAll(tags().keySet());

        assertEquals(List.of(), missing, "Testi olmayan gereksinimler");
    }

    @Test
    @DisplayName("Her test etiketi gereksinimlerde tanımlıdır")
    void tanimsizEtiketYok() throws IOException {
        var unknown = new ArrayList<>(tags().keySet());
        unknown.removeAll(requirements().keySet());

        assertEquals(List.of(), unknown, "Gereksinimlerde olmayan etiketler");
    }

    @Test
    @DisplayName("İzlenebilirlik matrisi günceldir")
    void matrisGuncel() throws IOException {
        String expected = matrix(requirements(), tags());
        if (Boolean.getBoolean("traceability.update")) Files.writeString(MATRIX, expected);

        assertEquals(expected, Files.exists(MATRIX) ? Files.readString(MATRIX) : "",
                "Güncellemek için: mvn test -Dtraceability.update=true");
    }
}
