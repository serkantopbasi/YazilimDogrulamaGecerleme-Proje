package com.yazilimdogrulama.analiz;

import java.util.List;

/** Özgün metinde işaretlenecek aralık [start, end) ve buna yol açan kurallar. */
public record Highlight(int start, int end, List<String> ruleIds) {

    public Highlight {
        ruleIds = List.copyOf(ruleIds);
    }
}
