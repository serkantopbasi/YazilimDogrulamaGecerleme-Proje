package com.yazilimdogrulama.analiz;

/** Bir risk kuralı: metin eşleşirse puan ekler ve gerekçe döner. */
public interface Rule {
    int points();

    String reason();

    /** @param text Türkçe küçük harfe çevrilmiş metin */
    boolean matches(String text);
}
