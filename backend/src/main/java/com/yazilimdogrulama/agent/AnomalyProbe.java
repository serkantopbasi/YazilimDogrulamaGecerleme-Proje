package com.yazilimdogrulama.agent;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Beklenmedik davranış taraması. LLM'in tahminine dayanmaz: her girdi için her zaman doğru olması gereken özellikleri
 * (aynı girdi aynı sonuç, büyük harfe duyarsızlık, masum ekin puanı düşürmemesi, puan-seviye uyumu, süre) ve bozuk
 * isteklerde sunucunun çökmemesini denetler.
 */
public class AnomalyProbe {

    private static final ObjectMapper JSON = new ObjectMapper();
    private static final Locale TR = Locale.forLanguageTag("tr");
    static final long MAX_MILLIS = 2000;
    private static final String HARMLESS = " Yarin gorusuruz.";

    /** Yapılan denetim sayısı ve bulunan aykırılıklar. */
    public record Report(int checks, List<String> findings) {
        public Report {
            findings = List.copyOf(findings);
        }
    }

    private record Answer(int status, int score, String level, long millis) {
    }

    private final HttpClient http = HttpClient.newHttpClient();
    private final String baseUrl;
    private final List<String> findings = new ArrayList<>();
    private int checks;

    public AnomalyProbe(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public Report probe(List<String> inputs) throws IOException, InterruptedException {
        findings.clear();
        checks = 0;
        for (String input : inputs) {
            probeInput(input);
        }
        rejected("bos metin", "{\"text\":\"\"}");
        rejected("text alani yok", "{}");
        rejected("sayi tipinde text", "{\"text\":5}");
        rejected("bozuk JSON", "{\"text\":");
        rejected("5001 karakter", JSON.writeValueAsString(Map.of("text", "a".repeat(5001))));
        return new Report(checks, List.copyOf(findings));
    }

    private void probeInput(String input) throws IOException, InterruptedException {
        Answer first = analyze(input);
        String name = "\"" + (input.length() <= 60 ? input : input.substring(0, 60) + "...") + "\"";
        check(first.status() == 200, name + " icin HTTP " + first.status());
        if (first.status() != 200) return;
        check(first.millis() <= MAX_MILLIS, name + " yaniti " + first.millis() + " ms surdu");
        check(first.score() >= 0 && first.score() <= 100 && levelFor(first.score()).equals(first.level()),
                name + " puan/seviye uyumsuz: " + first.score() + " " + first.level());

        Answer again = analyze(input);
        check(again.score() == first.score(),
                name + " ayni girdi farkli puan verdi: " + first.score() + " / " + again.score());
        Answer upper = analyze(input.toUpperCase(TR));
        check(upper.score() == first.score(),
                name + " buyuk harfle puan degisti: " + first.score() + " -> " + upper.score());
        Answer longer = analyze(input + HARMLESS);
        check(longer.score() >= first.score(),
                name + " sonuna zararsiz cumle eklenince puan dustu: " + first.score() + " -> " + longer.score());
    }

    /** Geçersiz istek 400 ile reddedilmeli; 200 veya 500 beklenmedik davranıştır. */
    private void rejected(String name, String body) throws IOException, InterruptedException {
        int status = post(body).statusCode();
        check(status == 400, name + " icin beklenen 400, gelen " + status);
    }

    private void check(boolean ok, String message) {
        checks++;
        if (!ok) findings.add(message);
    }

    private static String levelFor(int score) {
        return score >= 60 ? "YUKSEK" : score >= 30 ? "ORTA" : "DUSUK";
    }

    private Answer analyze(String text) throws IOException, InterruptedException {
        long start = System.nanoTime();
        HttpResponse<String> res = post(JSON.writeValueAsString(Map.of("text", text)));
        long millis = (System.nanoTime() - start) / 1_000_000;
        if (res.statusCode() != 200) return new Answer(res.statusCode(), -1, "", millis);
        JsonNode n = JSON.readTree(res.body());
        return new Answer(200, n.path("score").asInt(-1), n.path("level").asText(), millis);
    }

    private HttpResponse<String> post(String body) throws IOException, InterruptedException {
        return http.send(HttpRequest.newBuilder(URI.create(baseUrl + "/analyze"))
                .timeout(Duration.ofSeconds(30))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body)).build(), HttpResponse.BodyHandlers.ofString());
    }
}
