package com.yazilimdogrulama.analiz;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Metindeki bağlantıları bulur. Şemalı (http://, https://, www.) bağlantılara ek olarak,
 * dolandırıcılık mesajlarında sık görülen şemasız yazımları da yakalar: "bit.ly/abc123", "paypal-giris.xyz".
 * Girdi küçük harfe çevrilmiş metindir.
 */
final class LinkFinder {

    /** Şemalı bağlantı: http://, https:// veya www. ile başlar. */
    private static final Pattern WITH_SCHEME = Pattern.compile("(https?://|www\\.)[^\\s]+");
    /**
     * Şemasız alan adı: en az bir nokta ve harflerden oluşan uzantı. Önünde harf, rakam, '@' (e-posta), '.', '/' ve '-'
     * olmaması, şemalı bağlantıların ve e-posta adreslerinin içinde ikinci kez eşleşmeyi engeller.
     */
    private static final Pattern BARE = Pattern.compile(
            "(?<![\\p{L}\\p{N}@./-])(?:[a-z0-9-]+\\.)+[a-z]{2,}(?:[/?#][^\\s]*)?");

    private LinkFinder() {}

    static List<String> links(String text) {
        List<String> found = new ArrayList<>();
        var withScheme = WITH_SCHEME.matcher(text);
        while (withScheme.find()) found.add(withScheme.group());
        var bare = BARE.matcher(text);
        while (bare.find()) found.add(bare.group());
        return found;
    }

    /** Bağlantıdan şemayı, yolu, kimlik bilgisini ve portu atıp yalnızca alan adını döndürür. */
    static String host(String link) {
        String h = link.replaceFirst("^(https?://)?", "").split("[/?#]")[0];
        h = h.substring(h.lastIndexOf('@') + 1);
        int port = h.indexOf(':');
        return port >= 0 ? h.substring(0, port) : h;
    }

    /**
     * Alan adı kısaltma servisinin kendisi (bit.ly) veya alt alan adı mı; "t.co" "kontrol.com" ile karışmaz.
     * Şemasız yazımda yol da aranır: çalışan bir kısa bağlantı "bit.ly/abc123" biçimindedir, yalnız "bit.ly" sözü değil.
     */
    static boolean isShortener(String link, List<String> shorteners) {
        String host = host(link);
        boolean scheme = link.startsWith("http") || link.startsWith("www.");
        if (!scheme && !link.contains("/")) return false;
        return shorteners.stream().anyMatch(s -> host.equals(s) || host.endsWith("." + s) || (scheme && link.contains(s)));
    }
}
