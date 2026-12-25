package com.yazilimdogrulama.analiz;

import java.util.List;

/**
 * Birleşik anahtar kelime kuralı: her grup için en az bir kelime metinde geçmelidir (grupların VE'si,
 * grup içindeki kelimelerin VEYA'sı). Tek başına zararsız kelimelerin birlikte geçtiği kalıpları yakalar.
 */
public record KeywordGroupRule(String id, int points, String reason, List<List<String>> groups) implements Rule {

    public KeywordGroupRule {
        groups = List.copyOf(groups);
    }


    @Override
    public boolean matches(String text) {
        return groups.stream().allMatch(group -> group.stream().anyMatch(text::contains));
    }

    @Override
    public List<String> matchedTerms(String text) {
        return groups.stream().flatMap(List::stream).filter(text::contains).toList();
    }
}
