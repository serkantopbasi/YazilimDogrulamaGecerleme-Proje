package com.yazilimdogrulama.analiz;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * Geçerleme: kural motorunun etiketli mesajlardaki doğruluğu. Bir mesaj ORTA veya YUKSEK seviye alırsa
 * "dolandırıcılık olabilir" sayılır. Rapor: target/dogruluk-raporu.md
 *
 * <p>sinama.tsv kurallar iyileştirilirken incelenmez; bu yüzden hataları rapora yazılmaz.
 */
class DogrulukTest {

    private static final RiskAnalyzer ANALYZER = RiskAnalyzer.withDefaultRules();

    record Sonuc(int dogruPozitif, int yanlisPozitif, int yanlisNegatif, int dogruNegatif, List<String> hatalar) {
        double kesinlik() {
            return oran(dogruPozitif, dogruPozitif + yanlisPozitif);
        }

        double duyarlilik() {
            return oran(dogruPozitif, dogruPozitif + yanlisNegatif);
        }

        double f1() {
            return oran(2 * dogruPozitif, 2 * dogruPozitif + yanlisPozitif + yanlisNegatif);
        }

        private static double oran(int pay, int payda) {
            return payda == 0 ? 0 : (double) pay / payda;
        }
    }

    static Sonuc olc(String dosya) throws IOException {
        int dp = 0;
        int yp = 0;
        int yn = 0;
        int dn = 0;
        List<String> hatalar = new ArrayList<>();
        try (var in = DogrulukTest.class.getResourceAsStream("/veri/" + dosya)) {
            for (String satir : new String(in.readAllBytes(), StandardCharsets.UTF_8).split("\n")) {
                if (satir.isBlank() || satir.startsWith("#")) continue;
                String[] alan = satir.split("\t", 2);
                boolean dolandiricilik = switch (alan[0]) {
                    case "D" -> true;
                    case "G" -> false;
                    default -> throw new IllegalStateException("Bilinmeyen etiket: " + satir);
                };
                AnalysisResult r = ANALYZER.analyze(alan[1]);
                boolean uyardi = r.level() != RiskLevel.DUSUK;
                if (dolandiricilik && uyardi) dp++;
                else if (dolandiricilik) yn++;
                else if (uyardi) yp++;
                else dn++;
                if (dolandiricilik != uyardi) {
                    hatalar.add((dolandiricilik ? "KACAN " : "YANLIS ALARM ") + r.score() + " "
                            + r.signals().stream().map(Signal::id).toList() + " " + alan[1]);
                }
            }
        }
        return new Sonuc(dp, yp, yn, dn, hatalar);
    }

    private static String satir(String ad, Sonuc s) {
        return String.format(Locale.ROOT, "| %s | %d | %d | %d | %d | %.3f | %.3f | %.3f |%n", ad, s.dogruPozitif(),
                s.yanlisPozitif(), s.yanlisNegatif(), s.dogruNegatif(), s.kesinlik(), s.duyarlilik(), s.f1());
    }

    @Test
    @Tag("G-51")
    @DisplayName("Sitede yayımlanan sınama sayıları güncel ölçümle aynıdır")
    void sitedekiSayilarOlcumleAyni() throws IOException {
        Sonuc s = olc("sinama.tsv");
        JsonNode yayimlanan = new ObjectMapper()
                .readTree(Path.of("..", "frontend", "src", "data", "accuracy.json").toFile()).path("sonrasi");

        assertEquals(s.dogruPozitif(), yayimlanan.path("yakalanan").asInt());
        assertEquals(s.yanlisPozitif(), yayimlanan.path("yanlisAlarm").asInt());
        assertEquals(s.yanlisNegatif(), yayimlanan.path("kacan").asInt());
        assertEquals(s.dogruNegatif(), yayimlanan.path("dogruGecen").asInt());
    }

    @Test
    @Tag("G-45")
    void dogrulukRaporu() throws IOException {
        Sonuc gelistirme = olc("gelistirme.tsv");
        Sonuc sinama = olc("sinama.tsv");

        String rapor = "# Doğruluk raporu\n\n"
                + "| Küme | DP | YP | YN | DN | Kesinlik | Duyarlılık | F1 |\n|---|---|---|---|---|---|---|---|\n"
                + satir("geliştirme", gelistirme) + satir("sınama", sinama)
                + "\nGeliştirme kümesindeki hatalar:\n\n"
                + String.join("", gelistirme.hatalar().stream().map(h -> "- " + h + "\n").toList());
        Files.createDirectories(Path.of("target"));
        Files.writeString(Path.of("target", "dogruluk-raporu.md"), rapor);

        // Gerileme eşiği: ölçülen değerin biraz altı. Kural değişikliği doğruluğu düşürürse build kırılır.
        assertTrue(gelistirme.f1() >= 0.85, "geliştirme F1 " + gelistirme.f1());
        assertTrue(sinama.f1() >= 0.65, "sınama F1 " + sinama.f1());
    }
}
