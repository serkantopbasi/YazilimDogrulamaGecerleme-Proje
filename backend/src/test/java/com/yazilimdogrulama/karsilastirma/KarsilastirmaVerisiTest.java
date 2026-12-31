package com.yazilimdogrulama.karsilastirma;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** Sitede yayımlanan yapay zekâ sayıları, saklanan ham etiketlerden yeniden hesaplanır (model çağrılmaz). */
class KarsilastirmaVerisiTest {

    private static List<String[]> satirlar(String dosya) throws IOException {
        return Files.readAllLines(Path.of("src", "test", "resources", "veri", dosya)).stream()
                .filter(s -> !s.isBlank() && !s.startsWith("#")).map(s -> s.split("\t", 2)).toList();
    }

    @Test
    @Tag("G-52")
    @DisplayName("Yayımlanan karşılaştırma sayıları ham etiketlerle aynıdır")
    void yayimlananSayilarEtiketlerleAyni() throws IOException {
        List<Boolean> gercek = satirlar("sinama.tsv").stream().map(s -> s[0].equals("D")).toList();
        List<Boolean> birinci = new ArrayList<>();
        List<Boolean> ikinci = new ArrayList<>();
        int farkli = 0;
        for (String[] s : satirlar("yz-etiketleri.tsv")) {
            birinci.add(s[0].equals("D"));
            ikinci.add(s[1].equals("D"));
            if (!s[0].equals(s[1])) farkli++;
        }
        ObjectMapper json = new ObjectMapper();
        JsonNode yayimlanan = json.readTree(Path.of("..", "frontend", "src", "data", "llm.json").toFile());

        assertEquals(json.valueToTree(Counts.of(gercek, birinci)), yayimlanan.path("kosu1"));
        assertEquals(json.valueToTree(Counts.of(gercek, ikinci)), yayimlanan.path("kosu2"));
        assertEquals(farkli, yayimlanan.path("farkliCevap").asInt());
    }
}
