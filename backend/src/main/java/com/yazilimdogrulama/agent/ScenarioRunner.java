package com.yazilimdogrulama.agent;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;

/** Senaryoları çalışan /analyze API'sine gönderir ve beklenenle karşılaştırır. */
public class ScenarioRunner {

    private static final ObjectMapper JSON = new ObjectMapper();
    private final HttpClient http = HttpClient.newHttpClient();
    private final String baseUrl;
    private final List<String> log = new ArrayList<>();

    public ScenarioRunner(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    /** Çalıştırılan her istek için bir satır: girdi, HTTP durumu, süre ve yanıt. Hata nedeni analizine girdi olur. */
    public List<String> executionLog() {
        return List.copyOf(log);
    }

    public ScenarioResult run(Scenario s) throws IOException, InterruptedException {
        long start = System.nanoTime();
        ScenarioResult result = runRequest(s);
        long ms = (System.nanoTime() - start) / 1_000_000;
        log.add("[" + s.name() + "] girdi=\"" + shorten(s.input()) + "\" sure=" + ms + "ms sonuc="
                + result.actualLevel() + "/" + result.actualScore() + " gerekce=" + result.actualReasons());
        return result;
    }

    private static String shorten(String text) {
        String flat = text.replace("\n", " ");
        return flat.length() <= 120 ? flat : flat.substring(0, 120) + "...";
    }

    private ScenarioResult runRequest(Scenario s) throws IOException, InterruptedException {
        String body = JSON.writeValueAsString(java.util.Map.of("text", s.input()));
        HttpResponse<String> res = http.send(
                HttpRequest.newBuilder(URI.create(baseUrl + "/analyze"))
                        .header("Content-Type", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString(body)).build(),
                HttpResponse.BodyHandlers.ofString());
        if (res.statusCode() != 200) {
            return new ScenarioResult(s, -1, "HTTP " + res.statusCode(), List.of(res.body()), false);
        }
        JsonNode n = JSON.readTree(res.body());
        List<String> reasons = new ArrayList<>();
        n.path("reasons").forEach(r -> reasons.add(r.asText()));
        int score = n.path("score").asInt();
        String level = n.path("level").asText();
        boolean ok = level.equals(s.expectedLevel())
                && (s.expectedScore() == null || s.expectedScore() == score);
        return new ScenarioResult(s, score, level, reasons, ok);
    }
}
