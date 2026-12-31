package com.yazilimdogrulama.karsilastirma;

import java.util.List;

/** Gerçek etiketlerle tahminlerin karşılaştırması; alan adları arayüzdeki JSON ile aynıdır. */
public record Counts(int yakalanan, int yanlisAlarm, int kacan, int dogruGecen) {

    public static Counts of(List<Boolean> actual, List<Boolean> predicted) {
        if (actual.size() != predicted.size()) {
            throw new IllegalArgumentException("Etiket sayisi mesaj sayisina esit degil");
        }
        int tp = 0;
        int fp = 0;
        int fn = 0;
        int tn = 0;
        for (int i = 0; i < actual.size(); i++) {
            if (actual.get(i)) {
                if (predicted.get(i)) tp++;
                else fn++;
            } else if (predicted.get(i)) {
                fp++;
            } else {
                tn++;
            }
        }
        return new Counts(tp, fp, fn, tn);
    }
}
