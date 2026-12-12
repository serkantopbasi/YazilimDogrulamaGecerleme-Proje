package com.yazilimdogrulama.analiz;

import java.util.List;
import java.util.regex.Pattern;

/** Şüpheli bağlantı: riskli alan adı uzantısı, kısaltılmış bağlantı veya IP adresi. */
public record SuspiciousLinkRule(String id, int points, String reason) implements Rule {

    private static final Pattern URL = Pattern.compile("(https?://|www\\.)[^\\s]+");
    private static final List<String> RISKY_TLDS = List.of(".xyz", ".top", ".click", ".icu", ".tk");
    private static final List<String> SHORTENERS = List.of("bit.ly", "tinyurl.com", "t.co", "cutt.ly");
    private static final Pattern IP_HOST = Pattern.compile("https?://\\d{1,3}(\\.\\d{1,3}){3}");

    public SuspiciousLinkRule() {
        this("R4", 25, "Şüpheli bağlantı");
    }

    @Override
    public boolean matches(String text) {
        var m = URL.matcher(text);
        while (m.find()) {
            String url = m.group();
            if (IP_HOST.matcher(url).find()) return true;
            if (SHORTENERS.stream().anyMatch(url::contains)) return true;
            String host = url.replaceFirst("^(https?://)?", "").split("[/?#]")[0];
            if (RISKY_TLDS.stream().anyMatch(host::endsWith)) return true;
        }
        return false;
    }
}
