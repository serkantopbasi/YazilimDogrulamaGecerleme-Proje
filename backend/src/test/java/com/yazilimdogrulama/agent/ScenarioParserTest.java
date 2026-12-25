package com.yazilimdogrulama.agent;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.io.IOException;
import java.util.List;
import org.junit.jupiter.api.Test;

class ScenarioParserTest {

    @Test
    void duzJsonuParseEder() throws Exception {
        List<Scenario> l = ScenarioParser.parse(
                "{\"scenarios\":[{\"name\":\"a\",\"input\":\"hemen\",\"expectedLevel\":\"DUSUK\",\"expectedScore\":15}]}");
        assertEquals(1, l.size());
        assertEquals(15, l.get(0).expectedScore());
    }

    @Test
    void kodBlokCitiveAciklamaIcindekiJsonuBulur() throws Exception {
        String out = "Iste senaryolar:\n```json\n{\"scenarios\":[{\"input\":\"x\",\"expectedLevel\":\"orta\"}]}\n```\nBitti.";
        List<Scenario> l = ScenarioParser.parse(out);
        assertEquals("ORTA", l.get(0).expectedLevel());
        assertNull(l.get(0).expectedScore());
    }

    @Test
    void gecersizKayitlariAtlar() throws Exception {
        String out = "{\"scenarios\":[{\"input\":\"\",\"expectedLevel\":\"DUSUK\"},"
                + "{\"input\":\"a\",\"expectedLevel\":\"BILINMEYEN\"},"
                + "{\"input\":\"ok\",\"expectedLevel\":\"YUKSEK\"}]}";
        assertEquals(1, ScenarioParser.parse(out).size());
    }

    @Test
    void jsonYoksaHataFirlatir() {
        assertThrows(IOException.class, () -> ScenarioParser.parse("uzgunum yapamam"));
    }

    private static Scenario parseOne(String fields) throws Exception {
        var points = ScenarioParser.rulePoints("""
                - R1 Ödül iddiası (+30): x
                - R3 Acele ettirme (+15): y
                - R11 Kısaltılmış bağlantı + acele birleşimi (+20): z
                """);
        return ScenarioParser.parse("{\"scenarios\":[{\"input\":\"x\"," + fields + "}]}", points).get(0);
    }

    @org.junit.jupiter.api.Test
    void puanVeSeviyeKuralListesindenHesaplanir() throws Exception {
        Scenario s = parseOne("\"matchedRules\":[\"R1\",\"r3\",\"R3\"],\"expectedLevel\":\"DUSUK\",\"expectedScore\":30");
        org.junit.jupiter.api.Assertions.assertEquals(45, s.expectedScore());
        org.junit.jupiter.api.Assertions.assertEquals("ORTA", s.expectedLevel());
    }

    @org.junit.jupiter.api.Test
    void bosKuralListesiSifirPuandir() throws Exception {
        Scenario s = parseOne("\"matchedRules\":[],\"expectedLevel\":\"ORTA\",\"expectedScore\":40");
        org.junit.jupiter.api.Assertions.assertEquals(0, s.expectedScore());
        org.junit.jupiter.api.Assertions.assertEquals("DUSUK", s.expectedLevel());
    }

    @org.junit.jupiter.api.Test
    void bilinmeyenKuralVeyaListeYoksaModelinDegeriKalir() throws Exception {
        for (String fields : new String[] {"\"matchedRules\":[\"R99\"],", ""}) {
            Scenario s = parseOne(fields + "\"expectedLevel\":\"ORTA\",\"expectedScore\":40");
            org.junit.jupiter.api.Assertions.assertEquals(40, s.expectedScore());
        }
    }

    @org.junit.jupiter.api.Test
    void gercekGereksinimlerdenTumKurallarinPuaniOkunur() throws Exception {
        var points = ScenarioParser.rulePoints(
                java.nio.file.Files.readString(java.nio.file.Path.of("../docs/gereksinimler.md")));
        org.junit.jupiter.api.Assertions.assertEquals(
                java.util.List.of(30, 35, 15, 25, 30, 20, 25, 25, 30, 30, 20,
                        30, 20, 35, 30), java.util.List.copyOf(points.values()));
    }
}
