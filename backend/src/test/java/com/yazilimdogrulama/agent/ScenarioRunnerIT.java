package com.yazilimdogrulama.agent;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.sun.net.httpserver.HttpServer;
import com.yazilimdogrulama.Main;
import java.util.List;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** Integration test: agent'in senaryo çalıştırıcısı gerçek API'ye karşı çalışır. */
class ScenarioRunnerIT {

    private static HttpServer server;
    private static ScenarioRunner runner;

    @BeforeAll
    static void start() throws Exception {
        server = Main.createServer(0);
        server.start();
        runner = new ScenarioRunner("http://localhost:" + server.getAddress().getPort());
    }

    @AfterAll
    static void stop() {
        server.stop(0);
    }

    @Test
    void beklentiDogruysaGecer() throws Exception {
        ScenarioResult r = runner.run(new Scenario("a", "Ödül kazandınız, hemen girin", "ORTA", 45));
        assertTrue(r.passed());
        assertEquals(45, r.actualScore());
    }

    @Test
    void beklentiYanlisSaKalir() throws Exception {
        ScenarioResult r = runner.run(new Scenario("a", "Merhaba", "YUKSEK", null));
        assertFalse(r.passed());
        assertEquals("DUSUK", r.actualLevel());
    }

    @Test
    void agentUcTanUcaCalisir() throws Exception {
        LlmClient fake = (s, u) -> s.contains("test uzmani")
                ? "{\"scenarios\":[{\"name\":\"zararsiz\",\"input\":\"Merhaba\","
                        + "\"expectedLevel\":\"DUSUK\",\"expectedScore\":0}]}"
                : "analiz";
        AiTestAgent agent = new AiTestAgent(fake, runner);
        List<ScenarioResult> res = agent.execute(agent.generateScenarios("g", 1));
        assertEquals(1, res.size());
        assertTrue(res.get(0).passed());
    }

    @Test
    void calistirmaGunluguHerIstegiKaydeder() throws Exception {
        ScenarioRunner r = new ScenarioRunner("http://localhost:" + server.getAddress().getPort());
        r.run(new Scenario("gunluk", "hemen", "DUSUK", 15));
        assertEquals(1, r.executionLog().size());
        assertTrue(r.executionLog().get(0).contains("[gunluk]") && r.executionLog().get(0).contains("sure="));
    }
}
