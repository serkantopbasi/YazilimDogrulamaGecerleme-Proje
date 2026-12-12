package com.yazilimdogrulama.agent;

import com.yazilimdogrulama.Main;
import com.sun.net.httpserver.HttpServer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * AI Agent test aşamasının giriş noktası.
 * Ortam değişkenleri: GROQ_API_KEY (zorunlu), GROQ_MODEL, AGENT_BASE_URL (yoksa yerel sunucu açılır),
 * AGENT_SCENARIO_COUNT (varsayılan 12), AGENT_MAX_FAILURES (varsayılan 2).
 */
public class AgentMain {

    public static void main(String[] args) throws Exception {
        Path requirementsFile = Path.of(args.length > 0 ? args[0] : "../docs/gereksinimler.md");
        Path reportFile = Path.of(args.length > 1 ? args[1] : "target/ai-agent-report.md");
        int count = Integer.parseInt(System.getenv().getOrDefault("AGENT_SCENARIO_COUNT", "12"));
        int maxFailures = Integer.parseInt(System.getenv().getOrDefault("AGENT_MAX_FAILURES", "2"));

        String requirements = Files.readString(requirementsFile);
        String baseUrl = System.getenv("AGENT_BASE_URL");
        HttpServer local = null;
        if (baseUrl == null || baseUrl.isBlank()) {
            local = Main.createServer(0);
            local.start();
            baseUrl = "http://localhost:" + local.getAddress().getPort();
        }

        try {
            AiTestAgent agent = new AiTestAgent(GroqClient.fromEnv(), new ScenarioRunner(baseUrl));
            List<Scenario> scenarios = agent.generateScenarios(requirements, count);
            List<ScenarioResult> results = agent.execute(scenarios);
            String analysis = agent.analyzeFailures(requirements, results);

            String report = ReportWriter.toMarkdown(results, analysis);
            Files.createDirectories(reportFile.toAbsolutePath().getParent());
            Files.writeString(reportFile, report);
            System.out.println(report);

            long failed = results.stream().filter(r -> !r.passed()).count();
            if (failed > maxFailures) {
                System.err.println("AI Agent testi BASARISIZ: " + failed + " senaryo kaldi (izin: " + maxFailures + ")");
                System.exit(1);
            }
            System.out.println("AI Agent testi basarili.");
        } finally {
            if (local != null) local.stop(0);
        }
    }
}
