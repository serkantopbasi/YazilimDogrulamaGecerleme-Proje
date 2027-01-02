package com.yazilimdogrulama.analiz;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Kural tabanlı risk analizi. Aynı girdi her zaman aynı sonucu verir. */
public class RiskAnalyzer {

    private static final Locale TR = Locale.forLanguageTag("tr");

    /** Analiz edilebilecek en uzun metin (karakter). SMS ve e-posta için fazlasıyla yeterli. */
    public static final int MAX_TEXT_LENGTH = 5000;

    private final List<Rule> rules;

    public RiskAnalyzer(List<Rule> rules) {
        this.rules = List.copyOf(rules);
    }

    public static RiskAnalyzer withDefaultRules() {
        return new RiskAnalyzer(List.of(
                new KeywordRule("R1", 30, "Ödül kazandığınız iddiası",
                        List.of("kazandınız", "ödül", "çekiliş", "hediye")),
                new SafetyNoticeExemptRule(new KeywordRule("R2", 35, "Banka veya kart bilgisi isteme",
                        List.of("banka bilgi", "kart numara", "kart bilgi", "şifreniz", "cvv", "doğrulama kodu", "tc kimlik"))),
                new KeywordRule("R3", 15, "Acele ettirme",
                        List.of("hemen", "acil", "son dakika", "askıya", "24 saat")),
                new SuspiciousLinkRule(),
                new KeywordGroupRule("R5", 30, "IBAN veya hesap numarası isteme", List.of(
                        List.of("iban", "ıban", "hesap numara", "hesap no"),
                        List.of("gönder", "paylaş", "girin", "yazın", "bildir", "iletin", "doğrula", "güncelle"))),
                new KeywordGroupRule("R6", 20, "Sahte kargo bildirimi", List.of(
                        List.of("kargo", "paket", "gönderi", "kurye"),
                        List.of("teslim edilemedi", "teslim edilemeyen", "adres güncelle", "adres bilgi",
                                "gümrük", "ek ücret"),
                        List.of("http://", "https://", "www."))),
                new KeywordGroupRule("R7", 25, "Sahte kiralık veya satılık ilan", List.of(
                        List.of("kiralık", "satılık"),
                        List.of("kapora", "ön ödeme", "depozito", "peşin", "havale"))),
                new KeywordGroupRule("R8", 25, "Sahte iş ilanı", List.of(
                        List.of("iş ilanı", "iş fırsatı", "evden çalış", "ek gelir", "part time", "işe alım"),
                        List.of("günlük kazanç", "kayıt ücreti", "başlangıç ücreti", "evrak ücreti",
                                "ön ödeme", "kapora"))),
                new KeywordRule("R9", 30, "Yatırım ve kolay para vaadi",
                        List.of("garantili kazanç", "garantili getiri", "garantili kâr", "kesin kazanç",
                                "kolay para", "hızlı para", "katlayın", "kat kazan", "risksiz", "yatırım yap", "kazanç garanti",
                                "kazanabilirsiniz", "katına çıkar", "aylık sabit")),
                new BrandImpersonationRule(),
                new ShortLinkUrgencyRule(),
                new KeywordRule("R13", 30, "Para veya ön ücret isteme",
                        List.of("yatırmanız", "yatırmalısınız", "yatırın", "göndermen lazım", "gönderir misin",
                                "gönderirseniz", "aktarmanız", "yollar mısın", "tl lazım", "lira lazım", "kapora atın",
                                "dosya masrafı", "gümrük masraf", "işlem ücreti", "evrak ücreti", "başvuru ücreti",
                                "avukatlık ücreti", "teminat")),
                new KeywordRule("R14", 20, "Tehdit ve korkutma",
                        List.of("icra", "haciz", "yakalama kararı", "terör", "soruşturma", "cezanız", "kesilecek",
                                "kapanacak", "silinecek", "kilitlendi", "bloke")),
                new KeywordGroupRule("R15", 35, "Doğrulama kodu isteme", List.of(
                        List.of("kod", "haneli"),
                        List.of("bize iletin", "söyler misin", "paylaşır mısın", "bana at", "söyleyin", "okuyun"))),
                new ActionDomainRule()));
    }

    /** Tanımlı kuralların kimlikleri, işlendikleri sırayla. */
    public List<String> ruleIds() {
        return rules.stream().map(Rule::id).toList();
    }

    public AnalysisResult analyze(String text) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Metin bos olamaz");
        }
        if (text.length() > MAX_TEXT_LENGTH) {
            throw new IllegalArgumentException("Metin en fazla " + MAX_TEXT_LENGTH + " karakter olabilir");
        }
        String normalized = text.toLowerCase(TR);
        int total = 0;
        List<String> reasons = new ArrayList<>();
        List<Signal> signals = new ArrayList<>();
        List<Match> matches = new ArrayList<>();
        for (Rule rule : rules) {
            if (rule.matches(normalized)) {
                total += rule.points();
                reasons.add(rule.reason());
                signals.add(new Signal(rule.id(), rule.reason(), rule.points()));
                for (String term : rule.matchedTerms(normalized)) addMatches(matches, normalized, term, rule.id());
            }
        }
        int score = Math.min(total, 100);
        // Küçük harfe çevirme uzunluğu değiştirirse konumlar kayar; o nadir durumda işaretleme yapılmaz.
        boolean aligned = normalized.length() == text.length();
        List<Highlight> highlights = aligned ? merge(matches) : List.of();
        List<String> links = LinkFinder.links(normalized).stream()
                .map(RiskAnalyzer::trimPunctuation)
                .map(link -> aligned ? original(text, normalized, link) : link)
                .distinct()
                .toList();
        return new AnalysisResult(score, RiskLevel.fromScore(score), reasons, signals, highlights, links);
    }

    /** Bağlantının hedefi tek başına şüpheli mi (R4, R10 veya R16)? Bağlantı izleme sonucunda kullanılır. */
    public static boolean isRiskyAddress(String url) {
        String normalized = url.toLowerCase(Locale.ROOT);
        return new SuspiciousLinkRule().matches(normalized) || new BrandImpersonationRule().matches(normalized)
                || new ActionDomainRule().matches(normalized);
    }

    private record Match(int start, int end, String ruleId) {}

    private static void addMatches(List<Match> matches, String text, String term, String ruleId) {
        String t = trimPunctuation(term);
        for (int i = text.indexOf(t); i >= 0 && !t.isEmpty(); i = text.indexOf(t, i + t.length())) {
            matches.add(new Match(i, i + t.length(), ruleId));
        }
    }

    /** Çakışan aralıkları birleştirir; kural kimlikleri toplanır. */
    private static List<Highlight> merge(List<Match> matches) {
        List<Match> sorted = matches.stream().sorted(java.util.Comparator.comparingInt(Match::start)).toList();
        List<Highlight> result = new ArrayList<>();
        int start = -1;
        int end = -1;
        var ids = new java.util.LinkedHashSet<String>();
        for (Match m : sorted) {
            if (start >= 0 && m.start() >= end) {
                result.add(new Highlight(start, end, List.copyOf(ids)));
                ids.clear();
                start = -1;
            }
            if (start < 0) {
                start = m.start();
                end = m.end();
            } else {
                end = Math.max(end, m.end());
            }
            ids.add(m.ruleId());
        }
        if (start >= 0) result.add(new Highlight(start, end, List.copyOf(ids)));
        return result;
    }

    private static String trimPunctuation(String link) {
        return link.replaceFirst("(?<![.,;:!?)\\]\"'])[.,;:!?)\\]\"']+$", "");
    }

    /** Küçük harfli bağlantının özgün metindeki yazımı (kısa bağlantı yolları büyük/küçük harfe duyarlıdır). */
    private static String original(String text, String normalized, String link) {
        int i = normalized.indexOf(link);
        return i < 0 ? link : text.substring(i, i + link.length());
    }
}
