package com.yazilimdogrulama.gecmis;

import java.util.List;
import java.util.Map;

/** Bir istemcinin geçmişinden hesaplanan özet. rules: en çok tetiklenen başta. */
public record Stats(int total, Map<String, Integer> levels, List<RuleCount> rules) {

    public Stats {
        levels = Map.copyOf(levels);
        rules = List.copyOf(rules);
    }

    public record RuleCount(String id, int count) {}
}
