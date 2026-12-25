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
     * Şemasız alan adı adayı: harf, rakam, '-' ve '.' dizisi. Önünde harf, rakam, '@' (e-posta), '.', '/' ve '-'
     * olmaması, şemalı bağlantıların ve e-posta adreslerinin içinde ikinci kez eşleşmeyi engeller. Etiketler kodda
     * ayrılır: "(etiket.)+" biçimindeki iç içe tekrar, uzun girdilerde StackOverflowError veriyordu.
     */
    private static final Pattern CANDIDATE = Pattern.compile("(?<![\\p{L}\\p{N}@./-])[a-z0-9.-]++");
    /** Uzantı: en az iki harf. */
    private static final Pattern TLD = Pattern.compile("^[a-z]{2,}+");

    private LinkFinder() {}

    /**
     * Alan adı karşılaştırması için: Türkçe küçültme büyük "I" harfini "ı" yaptığından "BIT.LY" kaçıyordu; "ı" burada
     * "i" sayılır. Tireye benzeyen karakterler (U+2010, U+2011, U+2012) de "-" olur. Uzunluk değişmez.
     */
    static String fold(String text) {
        return text.replace('ı', 'i').replace('\u2010', '-').replace('\u2011', '-').replace('\u2012', '-');
    }

    /** Bulunan bağlantılar girdideki yazımıyla döner (işaretleme konumları için). */
    static List<String> links(String original) {
        String text = fold(original);
        List<String> found = new ArrayList<>();
        var withScheme = WITH_SCHEME.matcher(text);
        while (withScheme.find()) found.add(original.substring(withScheme.start(), withScheme.end()));
        var candidate = CANDIDATE.matcher(text);
        while (candidate.find()) {
            int length = domainLength(candidate.group());
            if (length == 0) continue;
            int end = candidate.start() + length;
            if (end < text.length() && "/?#".indexOf(text.charAt(end)) >= 0) {
                while (end < text.length() && !Character.isWhitespace(text.charAt(end))) end++;
            }
            found.add(original.substring(candidate.start(), end));
        }
        return found;
    }

    /** Adayın başındaki alan adının uzunluğu: en az bir nokta ve harflerden oluşan uzantı gerekir; yoksa 0. */
    private static int domainLength(String candidate) {
        int length = 0;
        int labelStart = 0;
        for (String label : candidate.split("\\.", -1)) {
            if (label.isEmpty()) break;
            var tld = TLD.matcher(label);
            if (labelStart > 0 && tld.find()) length = labelStart + tld.end();
            labelStart += label.length() + 1;
        }
        return length;
    }

    /** Bağlantıdan şemayı, yolu, kimlik bilgisini ve portu atıp yalnızca alan adını döndürür. */
    static String host(String link) {
        String h = fold(link).replaceFirst("^(https?://)?", "").split("[/?#]")[0];
        h = h.substring(h.lastIndexOf('@') + 1);
        int port = h.indexOf(':');
        if (port >= 0) h = h.substring(0, port);
        // Cümle sonu noktalaması ("https://x.xyz.") alan adına dahil değildir.
        int end = h.length();
        while (end > 0 && ".,;:!?)]\"'".indexOf(h.charAt(end - 1)) >= 0) end--;
        return h.substring(0, end);
    }

    /**
     * Alan adı kısaltma servisinin kendisi (bit.ly) veya alt alan adı mı; "t.co" "kontrol.com" ile karışmaz.
     * Şemasız yazımda yol da aranır: çalışan bir kısa bağlantı "bit.ly/abc123" biçimindedir, yalnız "bit.ly" sözü değil.
     */
    static boolean isShortener(String link, List<String> shorteners) {
        String host = host(link);
        link = fold(link);
        boolean scheme = link.startsWith("http") || link.startsWith("www.");
        if (!scheme && !link.contains("/")) return false;
        String folded = link;
        return shorteners.stream()
                .anyMatch(s -> host.equals(s) || host.endsWith("." + s) || (scheme && folded.contains(s)));
    }
}
