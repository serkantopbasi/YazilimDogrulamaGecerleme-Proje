package com.yazilimdogrulama.analiz;

import java.util.List;

/**
 * Kısaltılmış bağlantı (bit.ly gibi) ile acele ettirmenin birleşimi. Kısaltma hedef adresi gizler,
 * acele düşünmeyi engeller; ikisi birlikte tek başlarına olduklarından daha tehlikelidir.
 */
public record ShortLinkUrgencyRule(String id, int points, String reason) implements Rule {

    static final List<String> URGENCY = List.of("hemen", "acil", "son dakika", "askıya", "24 saat");

    public ShortLinkUrgencyRule() {
        this("R11", 20, "Kısaltılmış bağlantı ve acele birleşimi");
    }

    @Override
    public boolean matches(String text) {
        boolean urgent = URGENCY.stream().anyMatch(text::contains);
        if (!urgent) return false;
        return LinkFinder.links(text).stream()
                .anyMatch(url -> LinkFinder.isShortener(url, SuspiciousLinkRule.SHORTENERS));
    }

    @Override
    public List<String> matchedTerms(String text) {
        var terms = new java.util.ArrayList<>(URGENCY.stream().filter(text::contains).toList());
        LinkFinder.links(text).stream()
                .filter(url -> LinkFinder.isShortener(url, SuspiciousLinkRule.SHORTENERS))
                .forEach(terms::add);
        return terms;
    }
}
