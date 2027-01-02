package com.yazilimdogrulama.agent;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Agent mantığı sahte LLM ile test edilir: ağ ve API anahtarı gerekmez. */
class AiTestAgentTest {

    private static LlmClient fake(String answer) {
        return (system, user) -> answer;
    }

    @Test
    void senaryolariUretir() throws Exception {
        AiTestAgent agent = new AiTestAgent(
                fake("{\"scenarios\":[{\"name\":\"s\",\"input\":\"hemen\",\"expectedLevel\":\"DUSUK\"}]}"), null);
        assertEquals(1, agent.generateScenarios("gereksinim", 1).size());
    }

    @Test
    void llmGecerliSenaryoUretmezseHataFirlatir() {
        AiTestAgent agent = new AiTestAgent(fake("{\"scenarios\":[]}"), null);
        assertThrows(IOException.class, () -> agent.generateScenarios("g", 5));
    }

    private static final String GECERLI =
            "{\"scenarios\":[{\"name\":\"s\",\"input\":\"hemen\",\"expectedLevel\":\"DUSUK\"}]}";

    /** Sirayla verilen yanitlari donduren sahte LLM; calls[0] cagri sayisini tutar. */
    private static LlmClient sequence(int[] calls, String... answers) {
        return (system, user) -> answers[Math.min(calls[0]++, answers.length - 1)];
    }

    @Test
    void yarimJsonGelirseBirKezDahaIstenir() throws Exception {
        int[] calls = {0};
        AiTestAgent agent = new AiTestAgent(sequence(calls, "{\"scenarios\":[{\"name\":\"s\"}", GECERLI), null);
        assertEquals(1, agent.generateScenarios("g", 1).size());
        assertEquals(2, calls[0]);
    }

    @Test
    void surekliBozukYanitGelirseHataFirlatir() {
        int[] calls = {0};
        AiTestAgent agent = new AiTestAgent(sequence(calls, "bozuk"), null);
        assertThrows(IOException.class, () -> agent.generateScenarios("g", 1));
        assertEquals(AiTestAgent.SCENARIO_ATTEMPTS, calls[0]);
    }

    @Test
    void agHatasindaYenidenDenenmez() {
        int[] calls = {0};
        LlmClient offline = (s, u) -> {
            calls[0]++;
            throw new IOException("ag yok");
        };
        assertThrows(IOException.class, () -> new AiTestAgent(offline, null).generateScenarios("g", 1));
        assertEquals(1, calls[0]);
    }

    @Test
    void hepsiGectiyseLlmAnalizineGerekYok() throws Exception {
        LlmClient failing = (s, u) -> { throw new IOException("cagrilmamali"); };
        AiTestAgent agent = new AiTestAgent(failing, null);
        Scenario sc = new Scenario("a", "x", "DUSUK", 0);
        String analysis = agent.analyzeFailures("g",
                List.of(new ScenarioResult(sc, 0, "DUSUK", List.of(), true)));
        assertEquals("Tum senaryolar gecti.", analysis);
    }

    @Test
    void basarisizSenaryoVarsaLlmyeSorar() throws Exception {
        AiTestAgent agent = new AiTestAgent(fake("Beklenti yanlis uretilmis."), null);
        Scenario sc = new Scenario("a", "x", "YUKSEK", 90);
        String analysis = agent.analyzeFailures("g",
                List.of(new ScenarioResult(sc, 0, "DUSUK", List.of(), false)));
        assertEquals("Beklenti yanlis uretilmis.", analysis);
    }

    @Test
    void raporSayilariVeSonuclariIcerir() {
        Scenario ok = new Scenario("gecen", "a", "DUSUK", 0);
        Scenario bad = new Scenario("kalan|boru", "b", "YUKSEK", 90);
        String md = ReportWriter.toMarkdown(List.of(
                new ScenarioResult(ok, 0, "DUSUK", List.of(), true),
                new ScenarioResult(bad, 15, "DUSUK", List.of(), false)), "analiz");
        assertTrue(md.contains("Toplam: 2 | Gecen: 1 | Kalan: 1"));
        assertTrue(md.contains("GECTI") && md.contains("KALDI"));
        assertTrue(md.contains("kalan\\|boru"));
    }

    @Test
    void eksikTestOnerisiLlmdenGelir() throws Exception {
        AiTestAgent agent = new AiTestAgent(fake("R7 icin sinir deger testi eksik."), null);
        assertEquals("R7 icin sinir deger testi eksik.",
                agent.suggestMissingTests("gereksinim", "void test() {}"));
    }

    @Test
    void testKaynagiYoksaLlmCagrilmaz() throws Exception {
        LlmClient failing = (s, u) -> { throw new IOException("cagrilmamali"); };
        AiTestAgent agent = new AiTestAgent(failing, null);
        assertTrue(agent.suggestMissingTests("g", "  ").contains("bulunamadi"));
    }

    @Test
    void calistirmaGunluguLlmIstemineEklenir() throws Exception {
        StringBuilder gorulen = new StringBuilder();
        AiTestAgent agent = new AiTestAgent((s, u) -> {
            gorulen.append(u);
            return "tamam";
        }, null);
        Scenario sc = new Scenario("a", "x", "YUKSEK", 90);
        agent.analyzeFailures("g", List.of(new ScenarioResult(sc, 0, "DUSUK", List.of(), false)),
                List.of("[a] sure=912ms"));
        assertTrue(gorulen.toString().contains("[a] sure=912ms"));
    }

    @Test
    void raporUcBolumIcerir() {
        Scenario sc = new Scenario("a", "x", "DUSUK", 0);
        String md = ReportWriter.toMarkdown(List.of(new ScenarioResult(sc, 0, "DUSUK", List.of(), true)),
                "hepsi gecti", "R7 eksik");
        assertTrue(md.contains("## Senaryo Sonuclari"));
        assertTrue(md.contains("## Eksik Test Onerileri") && md.contains("R7 eksik"));
        assertTrue(md.contains("## Hata Nedeni Analizi") && md.contains("hepsi gecti"));
    }

    @Test
    void testEnvanteriKuralBasinaGirdileriSayar(@org.junit.jupiter.api.io.TempDir java.nio.file.Path dir)
            throws Exception {
        java.nio.file.Files.writeString(dir.resolve("OrnekTest.java"),
                "class OrnekTest { String a = \"hemen gel\"; String b = \"acil durum\"; String c = \"merhaba\"; }");
        String s = TestInventory.summarize(dir);
        assertTrue(s.contains("R3: 2 test girdisi | hemen gel | acil durum"), s);
        assertTrue(s.contains("R1: 0 test girdisi"), s);
        assertEquals("", TestInventory.summarize(dir.resolve("yok")));
    }

    @Test
    void testEnvanteriGercekTestlerdeHerKuraliGorur() throws Exception {
        String s = TestInventory.summarize(java.nio.file.Path.of("src/test/java"));
        assertTrue(!s.contains(": 0 test girdisi"), s);
        assertTrue(s.length() < 6000, "envanter " + s.length() + " karakter");
    }

    @Test
    void llmeYalnizcaKuralVeSeviyeBolumleriGider() {
        String doc = "# Baslik\ngiris\n## Kurallar ve puanlar\n- R1 Odul (+30)\n## API\nuc nokta\n"
                + "## Seviyeler\n0-29 DUSUK\n## Site\nmenu\n";
        String picked = AiTestAgent.ruleSections(doc);
        assertTrue(picked.contains("- R1 Odul (+30)") && picked.contains("0-29 DUSUK"));
        assertTrue(!picked.contains("uc nokta") && !picked.contains("menu") && !picked.contains("giris"));
        assertEquals("basliksiz metin", AiTestAgent.ruleSections("basliksiz metin"));
    }

    @Test
    void gercekGereksinimDosyasiylaHataAnaliziIstegiSiniraSigar() throws Exception {
        String requirements = java.nio.file.Files.readString(java.nio.file.Path.of("../docs/gereksinimler.md"));
        assertEquals(ScenarioParser.rulePoints(requirements).keySet().size(),
                ScenarioParser.rulePoints(AiTestAgent.ruleSections(requirements)).size());
        StringBuilder gorulen = new StringBuilder();
        AiTestAgent agent = new AiTestAgent((s, u) -> {
            gorulen.append(u);
            return "tamam";
        }, null);
        Scenario sc = new Scenario("a", "x".repeat(500), "YUKSEK", 90);
        List<ScenarioResult> kalanlar = java.util.Collections.nCopies(12,
                new ScenarioResult(sc, 0, "DUSUK", List.of(), false));
        agent.analyzeFailures(requirements, kalanlar, java.util.Collections.nCopies(12, "y".repeat(300)));
        // Turkce metinde kabaca 2 karakter = 1 token sayilir; 8000 sinirinda yanita da pay kalmali.
        assertTrue(gorulen.length() < 12_000, "istem " + gorulen.length() + " karakter");
        assertTrue(gorulen.toString().contains("(kisaltildi)"));
    }

    @Test
    void ikinciHesapUygulamaylaUyusursaBeklentiYanlisSayilir() throws Exception {
        String requirements = "## Kurallar\n- R1 Odul (+30)\n- R3 Acele (+15)\n";
        ScenarioResult wrongGuess = new ScenarioResult(new Scenario("a", "kazandiniz hemen", "ORTA", 30), 45, "ORTA",
                java.util.List.of(), false);
        ScenarioResult realBug = new ScenarioResult(new Scenario("b", "hemen", "DUSUK", 15), 0, "DUSUK",
                java.util.List.of(), false);
        AiTestAgent agent = new AiTestAgent((system, user) -> "{\"reviews\":["
                + "{\"index\":1,\"matchedRules\":[\"R1\",\"R3\"]},"
                + "{\"index\":2,\"matchedRules\":[\"R3\"]}]}", null);

        java.util.List<ScenarioResult> reviewed = agent.reviewFailures(requirements,
                java.util.List.of(wrongGuess, realBug));

        assertTrue(reviewed.get(0).wrongExpectation());
        assertTrue(!reviewed.get(0).failed());
        assertTrue(reviewed.get(1).failed(), "uygulama puani ikinci hesapla da uyusmuyorsa hata sayilmali");
        assertTrue(ReportWriter.toMarkdown(reviewed, null).contains("Kalan: 1 | Yanlis beklenti: 1"));
    }
}
