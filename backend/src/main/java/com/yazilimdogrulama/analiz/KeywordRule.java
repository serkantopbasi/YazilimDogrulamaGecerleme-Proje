package com.yazilimdogrulama.analiz;

import java.util.List;

/** Anahtar kelimelerden biri metinde geçiyorsa eşleşir. */
public record KeywordRule(int points, String reason, List<String> keywords) implements Rule {

    @Override
    public boolean matches(String text) {
        return keywords.stream().anyMatch(text::contains);
    }
}
