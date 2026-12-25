package com.yazilimdogrulama.analiz;

import java.util.List;

/** Anahtar kelimelerden biri metinde geçiyorsa eşleşir. */
public record KeywordRule(String id, int points, String reason, List<String> keywords) implements Rule {

    public KeywordRule {
        keywords = List.copyOf(keywords);
    }


    @Override
    public boolean matches(String text) {
        return keywords.stream().anyMatch(text::contains);
    }

    @Override
    public List<String> matchedTerms(String text) {
        return keywords.stream().filter(text::contains).toList();
    }
}
