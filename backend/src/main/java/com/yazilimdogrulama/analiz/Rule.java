package com.yazilimdogrulama.analiz;

/** Bir risk kuralı: metin eşleşirse puan ekler ve gerekçe döner. */
public interface Rule {
    /** Kural kimliği (R1, R2...). */
    String id();

    int points();

    String reason();

    /** @param text Türkçe küçük harfe çevrilmiş metin */
    boolean matches(String text);
}
