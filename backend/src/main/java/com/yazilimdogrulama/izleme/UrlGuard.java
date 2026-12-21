package com.yazilimdogrulama.izleme;

import java.net.Inet4Address;
import java.net.Inet6Address;
import java.net.InetAddress;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.UnknownHostException;
import java.util.Set;

/**
 * Bağlantı izleme için SSRF koruması. Sunucu kullanıcının verdiği adrese istek attığı için,
 * iç ağa (localhost, özel IP aralıkları, bulut metadata adresi) giden adresler reddedilir.
 * Aynı denetim yönlendirmenin her adımında yeniden yapılır.
 */
public final class UrlGuard {

    /** Adres reddedildiğinde fırlatılır; mesaj kullanıcıya gösterilebilir. */
    public static final class UnsafeUrlException extends Exception {
        public UnsafeUrlException(String message) {
            super(message);
        }
    }

    /** Alan adını IP adreslerine çevirir; testte sahtesi verilebilir. */
    @FunctionalInterface
    public interface Resolver {
        InetAddress[] resolve(String host) throws UnknownHostException;
    }

    private static final int MAX_LENGTH = 2048;
    private static final Set<Integer> ALLOWED_PORTS = Set.of(80, 443);

    private final Resolver resolver;
    private final boolean strict;

    private UrlGuard(Resolver resolver, boolean strict) {
        this.resolver = resolver;
        this.strict = strict;
    }

    /** Canlı kullanım: yalnızca genel (public) adresler, yalnızca 80 ve 443 portları. */
    public static UrlGuard strict() {
        return new UrlGuard(InetAddress::getAllByName, true);
    }

    /** Test için: sahte çözümleyici verilebilir, katı kurallar açık. */
    public static UrlGuard strict(Resolver resolver) {
        return new UrlGuard(resolver, true);
    }

    /** Yalnızca testte: yerel sahte sunucuya (localhost, rastgele port) izin verir. Canlıda kullanılmaz. */
    public static UrlGuard permissiveForTests() {
        return new UrlGuard(InetAddress::getAllByName, false);
    }

    /** Kullanıcının yazdığı metni adrese çevirir ("paypal.com" -> https://paypal.com) ve denetler. */
    public URI check(String raw) throws UnsafeUrlException {
        if (raw == null || raw.isBlank()) throw new UnsafeUrlException("Bağlantı boş olamaz");
        String text = raw.strip();
        if (text.length() > MAX_LENGTH) throw new UnsafeUrlException("Bağlantı çok uzun");
        if (text.chars().anyMatch(Character::isWhitespace)) throw new UnsafeUrlException("Bağlantıda boşluk olamaz");
        if (!text.contains("://")) text = "https://" + text;
        URI uri;
        try {
            uri = new URI(text);
        } catch (URISyntaxException e) {
            throw new UnsafeUrlException("Bağlantı biçimi geçersiz");
        }
        return check(uri);
    }

    /** Hazır adresi denetler; yönlendirme adımlarında kullanılır. */
    public URI check(URI uri) throws UnsafeUrlException {
        String scheme = uri.getScheme() == null ? "" : uri.getScheme().toLowerCase();
        if (!scheme.equals("http") && !scheme.equals("https")) {
            throw new UnsafeUrlException("Yalnızca http ve https bağlantıları izlenebilir");
        }
        String host = uri.getHost();
        if (host == null || host.isBlank()) throw new UnsafeUrlException("Bağlantıda alan adı bulunamadı");
        if (uri.getUserInfo() != null) {
            throw new UnsafeUrlException("Kullanıcı adı veya şifre içeren bağlantılar izlenmez");
        }
        int port = uri.getPort();
        if (strict && port != -1 && !ALLOWED_PORTS.contains(port)) {
            throw new UnsafeUrlException("Yalnızca 80 ve 443 portları izlenebilir");
        }
        InetAddress[] addresses;
        try {
            addresses = resolver.resolve(host);
        } catch (UnknownHostException e) {
            throw new UnsafeUrlException("Alan adı bulunamadı: " + host);
        }
        if (addresses.length == 0) throw new UnsafeUrlException("Alan adı bulunamadı: " + host);
        if (strict) {
            for (InetAddress a : addresses) {
                if (isInternal(a)) throw new UnsafeUrlException("İç ağa giden adresler izlenemez");
            }
        }
        return uri;
    }

    /** Genel internette olmayan (yerel, özel, ayrılmış) adres mi? */
    static boolean isInternal(InetAddress a) {
        if (a.isAnyLocalAddress() || a.isLoopbackAddress() || a.isLinkLocalAddress()
                || a.isSiteLocalAddress() || a.isMulticastAddress()) {
            return true;
        }
        byte[] b = a.getAddress();
        if (a instanceof Inet4Address) {
            int first = b[0] & 0xff;
            int second = b[1] & 0xff;
            if (first == 0) return true; // 0.0.0.0/8
            if (first == 100 && second >= 64 && second <= 127) return true; // 100.64.0.0/10 (CGNAT)
            if (first == 192 && second == 0 && (b[2] & 0xff) == 0) return true; // 192.0.0.0/24
            if (first == 198 && (second == 18 || second == 19)) return true; // 198.18.0.0/15
            return first >= 240; // 240.0.0.0/4 ayrılmış ve yayın
        }
        if (a instanceof Inet6Address) {
            return (b[0] & 0xfe) == 0xfc; // fc00::/7 (özel yerel)
        }
        return false;
    }
}
