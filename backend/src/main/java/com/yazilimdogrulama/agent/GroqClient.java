package com.yazilimdogrulama.agent;

import com.fasterxml.jackson.databind.JsonNode;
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
public class GroqClient implements LlmClient {

    private static final ObjectMapper JSON = new ObjectMapper();
    private static final URI ENDPOINT = URI.create("https://api.groq.com/openai/v1/chat/completions");

    private final String apiKey;
    private final String model;
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(15)).build();

    public GroqClient(String apiKey, String model) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalArgumentException("GROQ_API_KEY tanimli degil");
        }
        this.apiKey = apiKey;
        this.model = model;
    }

    public static GroqClient fromEnv() {
        return new GroqClient(System.getenv("GROQ_API_KEY"),
                System.getenv().getOrDefault("GROQ_MODEL", "openai/gpt-oss-120b"));
    }

    @Override
    public String complete(String systemPrompt, String userPrompt) throws IOException, InterruptedException {
        ObjectNode body = JSON.createObjectNode();
        body.put("model", model);
        body.put("temperature", 0.2);
        ArrayNode messages = body.putArray("messages");
        messages.addObject().put("role", "system").put("content", systemPrompt);
        messages.addObject().put("role", "user").put("content", userPrompt);

        HttpRequest req = HttpRequest.newBuilder(ENDPOINT)
                .timeout(Duration.ofSeconds(90))
                .header("Authorization", "Bearer " + apiKey)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(JSON.writeValueAsString(body)))
                .build();
        HttpResponse<String> res = http.send(req, HttpResponse.BodyHandlers.ofString());
        if (res.statusCode() != 200) {
            // Yanıt gövdesi anahtar içermez, ama yine de kısaltılmış yazılır.
            String snippet = res.body().substring(0, Math.min(200, res.body().length()));
            throw new IOException("LLM istegi basarisiz: HTTP " + res.statusCode() + " " + snippet);
        }
        JsonNode content = JSON.readTree(res.body()).path("choices").path(0).path("message").path("content");
        if (content.isMissingNode() || content.asText().isBlank()) {
            throw new IOException("LLM bos yanit dondu");
        }
        return content.asText();
    }
}
