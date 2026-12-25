package com.yazilimdogrulama.gecmis;

/** Geçmişteki bir analiz kaydı. Gizlilik için tam metin değil, yalnızca özeti (ilk 80 karakter) tutulur.
 * createdAt ISO-8601 (UTC) metnidir. */
public record HistoryEntry(long id, String summary, int score, String level, String createdAt) {}
