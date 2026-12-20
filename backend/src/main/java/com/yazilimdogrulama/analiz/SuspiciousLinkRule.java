package com.yazilimdogrulama.analiz;

import java.util.List;
import java.util.regex.Pattern;

/** Şüpheli bağlantı: riskli alan adı uzantısı, kısaltılmış bağlantı veya IP adresi. Şemasız yazımlar da (bit.ly/x) denetlenir. */
public record SuspiciousLinkRule(String id, int points, String reason) implements Rule {

    private static final List<String> RISKY_TLDS = List.of(".xyz", ".top", ".click", ".icu", ".tk");
    static final List<String> SHORTENERS = List.of("bit.ly", "tinyurl.com", "t.co", "cutt.ly");
    private static final Pattern IP_HOST = Pattern.compile("https?://\\d{1,3}(\\.\\d{1,3}){3}");

    public SuspiciousLinkRule() {
        this("R4", 25, "Şüpheli bağlantı");
    }

    @Override
    public boolean matches(String text) {
        for (String url : LinkFinder.links(text)) {
            if (IP_HOST.matcher(url).find()) return true;
            if (LinkFinder.isShortener(url, SHORTENERS)) return true;
            String host = LinkFinder.host(url);
            if (RISKY_TLDS.stream().anyMatch(host::endsWith)) return true;
        }
        return false;
    }
}
