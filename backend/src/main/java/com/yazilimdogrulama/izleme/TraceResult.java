package com.yazilimdogrulama.izleme;

import java.util.List;

/**
 * Bağlantı izleme sonucu.
 *
 * @param hops        istek atılan her adım (ilki kullanıcının verdiği adres)
 * @param finalUrl    zincirin sonunda ulaşılan adres
 * @param finalHost   son adresin alan adı
 * @param hostChanged son alan adı ilk alan adından farklı mı (www. farkı sayılmaz)
 * @param outcome     TAMAM, ADIM_SINIRI, DONGU, GUVENSIZ, ZAMAN_ASIMI veya ULASILAMADI
 * @param message     kullanıcıya gösterilecek açıklama
 * @param elapsedMs   toplam süre
 */
public record TraceResult(
        List<Hop> hops, String finalUrl, String finalHost, boolean hostChanged,
        String outcome, String message, long elapsedMs) {

    public TraceResult {
        hops = List.copyOf(hops);
    }


    /** Zincirdeki tek adım: adres, alan adı ve HTTP durum kodu (bağlanılamadıysa 0). */
    public record Hop(String url, String host, int status) {}
}
