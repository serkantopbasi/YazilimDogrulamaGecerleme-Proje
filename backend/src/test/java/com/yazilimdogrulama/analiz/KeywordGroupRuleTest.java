package com.yazilimdogrulama.analiz;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class KeywordGroupRuleTest {

    private final KeywordGroupRule rule = new KeywordGroupRule("T", 10, "Test",
            List.of(List.of("a1", "a2"), List.of("b1")));

    @Test
    void butunGruplardanBirerKelimeVarsaEslesir() {
        assertTrue(rule.matches("xx a2 yy b1"));
    }

    @Test
    void gruplardanBiriEksikseEslesmez() {
        assertFalse(rule.matches("sadece a1"));
        assertFalse(rule.matches("sadece b1"));
    }

    @Test
    void bosMetinEslesmez() {
        assertFalse(rule.matches(""));
    }
}
