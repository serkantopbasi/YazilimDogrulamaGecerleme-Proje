package com.yazilimdogrulama.analiz;

import java.util.List;

/**
 * Bankaların kendi uyarı mesajları ("bu kodu kimseyle paylaşmayın") hassas ifadeler içerir. Böyle bir uyarı varsa ve
 * mesajda hiç bağlantı yoksa sarılan kural eşleşmez. Bağlantı varsa uyarı cümlesi kuralı susturamaz.
 */
record SafetyNoticeExemptRule(Rule rule) implements Rule {

    private static final List<String> NOTICES = List.of(
            "paylaşmayın", "söylemeyin", "vermeyin", "hiçbir zaman", "istemez");

    @Override
    public String id() {
        return rule.id();
    }

    @Override
    public int points() {
        return rule.points();
    }

    @Override
    public String reason() {
        return rule.reason();
    }

    @Override
    public boolean matches(String text) {
        boolean notice = NOTICES.stream().anyMatch(text::contains) && LinkFinder.links(text).isEmpty();
        return !notice && rule.matches(text);
    }

    @Override
    public List<String> matchedTerms(String text) {
        return matches(text) ? rule.matchedTerms(text) : List.of();
    }
}
