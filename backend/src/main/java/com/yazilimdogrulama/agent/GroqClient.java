package com.yazilimdogrulama.agent;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/** Groq (OpenAI uyumlu) chat completions istemcisi. Anahtar ortam değişkeninden okunur. */
public final class GroqClient implements LlmClient {

    private static final ObjectMapper JSON = new ObjectMapper();
    private static final URI ENDPOINT = URI.create("https://api.groq.com/openai/v1/chat/completions");

    /** 429 (dakikalık token sınırı) için toplam deneme sayısı ve tek seferde en fazla bekleme. */
    static final int MAX_ATTEMPTS = 4;
    /** Boş yanıt için toplam deneme sayısı; web isteğinde kullanıcı bekletilmediği için daha az. */
    static final int ANSWER_ATTEMPTS = 4;
    private static final int WEB_ANSWER_ATTEMPTS = 2;
    private static final long MAX_WAIT_MS = 90_000;
    private static final long DEFAULT_WAIT_MS = 30_000;

    /** Bekleme işlemi; testte gerçek uyku yerine sahtesi verilir. */
    @FunctionalInterface
    interface Sleeper {
        void sleep(long millis) throws InterruptedException;
    }

    private final URI endpoint;
    private final int maxAttempts;
    private final Duration timeout;
    private final Sleeper sleeper;
    private final String apiKey;
    private final String model;
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(15)).build();

    public GroqClient(String apiKey, String model) {
        this(apiKey, model, ENDPOINT, Thread::sleep);
    }

    GroqClient(String apiKey, String model, URI endpoint, Sleeper sleeper) {
        this(apiKey, model, endpoint, sleeper, MAX_ATTEMPTS, Duration.ofSeconds(90));
    }

    private GroqClient(String apiKey, String model, URI endpoint, Sleeper sleeper, int maxAttempts, Duration timeout) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalArgumentException("GROQ_API_KEY tanimli degil");
        }
        this.apiKey = apiKey;
        this.model = model;
        this.endpoint = endpoint;
        this.sleeper = sleeper;
        this.maxAttempts = maxAttempts;
        this.timeout = timeout;
    }

    public static GroqClient fromEnv() {
        return new GroqClient(System.getenv("GROQ_API_KEY"),
                System.getenv().getOrDefault("GROQ_MODEL", "openai/gpt-oss-120b"));
    }

    /** Web isteği için: kullanıcı bekletilmez, sınıra takılınca yeniden denenmez ve süre kısadır. */
    public static GroqClient forWeb(String apiKey) {
        return new GroqClient(apiKey, System.getenv().getOrDefault("GROQ_MODEL", "openai/gpt-oss-120b"), ENDPOINT,
                Thread::sleep, 1, Duration.ofSeconds(20));
    }

    /** Sunucunun retry-after (saniye) değeri; yoksa veya okunamazsa 30 sn, en fazla 90 sn. */
    static long waitMillis(String retryAfter) {
        if (retryAfter == null) return DEFAULT_WAIT_MS;
        try {
            double seconds = Double.parseDouble(retryAfter.strip());
            if (!(seconds >= 0)) return DEFAULT_WAIT_MS;
            return Math.min(MAX_WAIT_MS, (long) Math.ceil(seconds) * 1000 + 1000);
        } catch (NumberFormatException e) {
            return DEFAULT_WAIT_MS;
        }
    }

    @Override
    public String complete(String systemPrompt, String userPrompt) throws IOException, InterruptedException {
        ObjectNode body = JSON.createObjectNode();
        body.put("model", model);
        body.put("temperature", 0.2);
        ArrayNode messages = body.putArray("messages");
        messages.addObject().put("role", "system").put("content", systemPrompt);
        messages.addObject().put("role", "user").put("content", userPrompt);

        HttpRequest req = HttpRequest.newBuilder(endpoint)
                .timeout(timeout)
                .header("Authorization", "Bearer " + apiKey)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(JSON.writeValueAsString(body)))
                .build();
        // Model ara sira bos yanit donduruyor; pipeline'i kirmadan yeniden istenir.
        int answerAttempts = maxAttempts > 1 ? ANSWER_ATTEMPTS : WEB_ANSWER_ATTEMPTS;
        for (int answer = 1; answer <= answerAttempts; answer++) {
            String content = content(send(req));
            if (!content.isBlank()) return content;
            System.out.println("LLM bos yanit dondu.");
        }
        throw new IOException("LLM bos yanit dondu");
    }

    private String content(HttpResponse<String> res) throws IOException {
        if (res.statusCode() != 200) {
            // Yanıt gövdesi anahtar içermez, ama yine de kısaltılmış yazılır.
            String snippet = res.body().substring(0, Math.min(200, res.body().length()));
            throw new IOException("LLM istegi basarisiz: HTTP " + res.statusCode() + " " + snippet);
        }
        return JSON.readTree(res.body()).path("choices").path(0).path("message").path("content").asText("");
    }

    /** İsteği gönderir; 429 gelirse bekleyip yeniden dener. */
    private HttpResponse<String> send(HttpRequest req) throws IOException, InterruptedException {
        HttpResponse<String> res = http.send(req, HttpResponse.BodyHandlers.ofString());
        for (int attempt = 1; res.statusCode() == 429 && attempt < maxAttempts; attempt++) {
            long wait = waitMillis(res.headers().firstValue("retry-after").orElse(null));
            System.out.println("LLM sinirina takildi (429), " + wait / 1000 + " sn sonra tekrar denenecek.");
            sleeper.sleep(wait);
            res = http.send(req, HttpResponse.BodyHandlers.ofString());
        }
        return res;
    }
}
