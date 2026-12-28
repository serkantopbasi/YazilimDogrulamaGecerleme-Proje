package com.yazilimdogrulama.gecmis;

import java.util.regex.Pattern;

/**
 * Metin saklanmadan veya üçüncü tarafa gönderilmeden önce kişisel olabilecek parçaları gizler: e-posta, IBAN ve
 * 4 veya daha fazla rakamlı diziler (telefon, kart, TC kimlik, onay kodu). Adlar gizlenmez.
 */
public final class PersonalData {

    private static final Pattern EMAIL = Pattern.compile(
            "[\\p{L}\\p{N}._%+-]{1,64}@[\\p{L}\\p{N}-]{1,63}(\\.[\\p{L}]{2,24}){1,4}");
    private static final Pattern IBAN = Pattern.compile("(?i)\\bTR\\d{2}( ?\\d){22}\\b");
    /**
     * Rakam ve ayraç dizisi. Tekrar bir grup üzerinde değil karakter sınıfında: "(ayraç? rakam)+" biçimi uzun
     * girdide StackOverflowError veriyordu.
     */
    private static final Pattern DIGITS = Pattern.compile("\\d[\\d .()-]*+");

    private PersonalData() {}

    public static String mask(String text) {
        String masked = EMAIL.matcher(text).replaceAll("[e-posta]");
        masked = IBAN.matcher(masked).replaceAll("[iban]");
        return DIGITS.matcher(masked).replaceAll(m -> maskDigits(m.group()));
    }

    private static String maskDigits(String run) {
        if (run.chars().filter(Character::isDigit).count() < 4) return run;
        int end = run.length();
        while (!Character.isDigit(run.charAt(end - 1))) end--;
        return "[sayı]" + run.substring(end);
    }
}
