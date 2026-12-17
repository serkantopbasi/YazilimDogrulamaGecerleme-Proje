package com.yazilimdogrulama.agent;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** Test klasöründeki Java dosyalarını okuyup LLM'e verilecek tek bir metne çevirir (boyut sınırlı). */
public class TestSourceReader {

    public static String read(Path testDir, int maxChars) throws IOException {
        if (!Files.isDirectory(testDir)) return "";
        List<Path> files;
        try (Stream<Path> s = Files.walk(testDir)) {
            files = s.filter(p -> p.toString().endsWith(".java")).sorted().toList();
        }
        StringBuilder sb = new StringBuilder();
        for (Path f : files) {
            String name = testDir.relativize(f).toString();
            String body = Files.readString(f);
            // Yalnızca test yöntemi adları ve açıklamaları yeterli: import ve gövde satırları token israfı.
            String summary = body.lines()
                    .filter(l -> l.contains("@DisplayName") || l.contains("void ") || l.contains("class "))
                    .map(String::strip).collect(Collectors.joining("\n"));
            sb.append("// ").append(name).append("\n").append(summary).append("\n\n");
            if (sb.length() >= maxChars) break;
        }
        return sb.length() <= maxChars ? sb.toString() : sb.substring(0, maxChars);
    }
}
