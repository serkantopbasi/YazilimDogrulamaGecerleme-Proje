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
}
