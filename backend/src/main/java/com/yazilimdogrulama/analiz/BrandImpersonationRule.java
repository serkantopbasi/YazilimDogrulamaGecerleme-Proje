package com.yazilimdogrulama.analiz;

import java.util.List;
import java.util.Map;

/**
 * Marka taklidi alan adı. Metindeki bağlantının alan adı ya
 * (a) rakamla yazılmış bir marka taklidi içerir (paypa1, g4ranti, 1sbank) ya da
 * (b) bir Türk banka/e-devlet marka adını içerir ama markanın gerçek alan adı değildir (garanti-giris.com).
 * PayPal gibi yabancı markalar için yalnızca (a) denetlenir.
 */
public record BrandImpersonationRule(String id, int points, String reason) implements Rule {

    /** Marka adı -> gerçek alan adları. */
    private static final Map<String, List<String>> BRANDS = Map.ofEntries(
            Map.entry("paypal", List.of("paypal.com")),
            Map.entry("google", List.of("google.com")),
            Map.entry("garanti", List.of("garantibbva.com.tr")),
            Map.entry("akbank", List.of("akbank.com")),
            Map.entry("ziraat", List.of("ziraatbank.com.tr")),
            Map.entry("isbank", List.of("isbank.com.tr")),
            Map.entry("yapikredi", List.of("yapikredi.com.tr")),
            Map.entry("trendyol", List.of("trendyol.com")),
            Map.entry("hepsiburada", List.of("hepsiburada.com")),
            Map.entry("e-devlet", List.of("turkiye.gov.tr")),
            Map.entry("edevlet", List.of("turkiye.gov.tr")));

    /** Karakter taklidine ek olarak ad içerme denetimi de yapılan Türk markaları. */
    private static final List<String> TR_BRANDS = List.of(
            "garanti", "akbank", "ziraat", "isbank", "yapikredi", "e-devlet", "edevlet");

    public BrandImpersonationRule() {
        this("R10", 30, "Marka taklidi yapan alan adı");
    }

    @Override
    public boolean matches(String text) {
        return !matchedTerms(text).isEmpty();
    }

    @Override
    public List<String> matchedTerms(String text) {
        return LinkFinder.links(text).stream().filter(link -> impersonates(LinkFinder.host(link))).toList();
    }

    private static boolean impersonates(String host) {
        for (var brand : BRANDS.entrySet()) {
            String name = brand.getKey();
            if (brand.getValue().stream().anyMatch(d -> host.equals(d) || host.endsWith("." + d))) {
                continue; // gerçek alan adı
            }
            if (TR_BRANDS.contains(name) && host.contains(name)) return true;
            if (!host.contains(name) && (lookalike(host, 'l').contains(name) || lookalike(host, 'i').contains(name))) {
                return true;
            }
        }
        return false;
    }

    /** Rakamları benzer harflere çevirir; "1" hem l hem i olabildiği için hangisi olacağı parametredir. */
    private static String lookalike(String host, char one) {
        return host.replace('0', 'o').replace('3', 'e').replace('4', 'a').replace('5', 's').replace('1', one);
    }
}
