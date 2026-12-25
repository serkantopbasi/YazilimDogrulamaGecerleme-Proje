package com.yazilimdogrulama.analiz;

import java.util.List;

/**
 * İşlem sözcüklü tireli alan adı ("ptt-kargo-odeme.com"). Gerçek kurumlar ödeme ve giriş sayfalarını kendi alan
 * adlarında tutar. R10'un zaten yakaladığı marka taklitleri ikinci kez puanlanmaz.
 */
record ActionDomainRule(String id, int points, String reason) implements Rule {

    private static final List<String> WORDS = List.of("odeme", "iade", "giris", "onay", "dogrula", "guncelle",
            "kampanya", "hediye", "destek", "sorgu", "bloke", "promosyon", "ceza");

    ActionDomainRule() {
        this("R16", 30, "İşlem sözcüklü şüpheli alan adı");
    }

    @Override
    public boolean matches(String text) {
        return !matchedTerms(text).isEmpty();
    }

    @Override
    public List<String> matchedTerms(String text) {
        var brand = new BrandImpersonationRule();
        return LinkFinder.links(text).stream().filter(link -> {
            String host = LinkFinder.host(link);
            return host.contains("-") && WORDS.stream().anyMatch(host::contains) && !brand.matches(link);
        }).toList();
    }
}
