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

    private static List<String> runnerLog(ScenarioRunner runner) {
        return runner.executionLog();
    }

    public static void main(String[] args) throws Exception {
        Path requirementsFile = Path.of(args.length > 0 ? args[0] : "../docs/gereksinimler.md");
        Path reportFile = Path.of(args.length > 1 ? args[1] : "target/ai-agent-report.md");
        int count = Integer.parseInt(System.getenv().getOrDefault("AGENT_SCENARIO_COUNT", "12"));
        int maxFailures = Integer.parseInt(System.getenv().getOrDefault("AGENT_MAX_FAILURES", "2"));

        // [G-01] gibi izlenebilirlik kimlikleri LLM için anlamsız; token sınırı için çıkarılır.
        String requirements = Files.readString(requirementsFile).replaceAll("\\[(G-\\d+|R12)\\] ?", "");
        String baseUrl = System.getenv("AGENT_BASE_URL");
        HttpServer local = null;
        if (baseUrl == null || baseUrl.isBlank()) {
            local = Main.createServer(0);
            local.start();
            baseUrl = "http://localhost:" + local.getAddress().getPort();
        }

        try {
            ScenarioRunner agentRunner = new ScenarioRunner(baseUrl);
            AiTestAgent agent = new AiTestAgent(GroqClient.fromEnv(), agentRunner);
            List<Scenario> scenarios = agent.generateScenarios(requirements, count);
            List<ScenarioResult> results = agent.execute(scenarios);
            try {
                results = agent.reviewFailures(requirements, results);
            } catch (Exception e) {
                // Denetim yapılamazsa ilk sonuçlar geçerlidir.
                System.out.println("Ikinci hesap yapilamadi: " + e.getMessage());
            }
            String analysis;
            try {
                analysis = agent.analyzeFailures(requirements, results, runnerLog(agentRunner));
            } catch (Exception e) {
                // Analiz bilgi amaçlıdır; işin sonucunu yalnızca kalan senaryo sayısı belirler.
                analysis = "Analiz uretilemedi: " + e.getMessage();
            }
            // Beklenmedik davranış taraması LLM'den bağımsızdır; girdiler senaryo girdileridir.
            AnomalyProbe.Report probe = new AnomalyProbe(baseUrl)
                    .probe(scenarios.stream().map(Scenario::input).toList());
            String missing;
            try {
                String inventory = TestInventory.summarize(
                        Path.of(System.getenv().getOrDefault("AGENT_TEST_DIR", "src/test/java")));
                missing = agent.suggestMissingTests(requirements, inventory);
            } catch (Exception e) {
                missing = "Oneri uretilemedi: " + e.getMessage();
            }

            String report = ReportWriter.toMarkdown(results, analysis, missing, probe);
            String summaryFile = System.getenv("GITHUB_STEP_SUMMARY");
            if (summaryFile != null && !summaryFile.isBlank()) {
                Files.writeString(Path.of(summaryFile), report, java.nio.file.StandardOpenOption.APPEND,
                        java.nio.file.StandardOpenOption.CREATE);
            }
            Path reportDir = reportFile.toAbsolutePath().getParent();
            if (reportDir != null) Files.createDirectories(reportDir);
            Files.writeString(reportFile, report);
            System.out.println(report);

            long failed = results.stream().filter(ScenarioResult::failed).count();
            if (failed > maxFailures) {
                System.err.println("AI Agent testi BASARISIZ: " + failed + " senaryo kaldi (izin: " + maxFailures + ")");
                System.exit(1);
            }
            if (!probe.findings().isEmpty()) {
                System.err.println("AI Agent testi BASARISIZ: " + probe.findings().size() + " beklenmedik davranis");
                System.exit(1);
            }
            System.out.println("AI Agent testi basarili.");
        } finally {
            if (local != null) local.stop(0);
        }
    }
}
