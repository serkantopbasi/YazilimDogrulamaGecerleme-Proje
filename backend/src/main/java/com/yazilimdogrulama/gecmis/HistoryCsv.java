package com.yazilimdogrulama.gecmis;

import java.util.List;

/**
 * Geçmişi CSV'ye çevirir. Türkçe Excel için ayraç ";" ve başta UTF-8 BOM vardır. Özet, dolandırıcının yazdığı metin
 * olabileceğinden "=", "+", "-", "@" ile başlayan hücreler formül olarak çalışmasın diye tırnak işaretiyle başlatılır.
 */
public final class HistoryCsv {

    static final String HEADER = "\uFEFFTarih;Puan;Seviye;Mesaj özeti\r\n";

    private HistoryCsv() {}

    public static String of(List<HistoryEntry> entries) {
        StringBuilder csv = new StringBuilder(HEADER);
        for (HistoryEntry e : entries) {
            csv.append(cell(e.createdAt())).append(';')
                    .append(e.score()).append(';')
                    .append(cell(e.level())).append(';')
                    .append(cell(e.summary())).append("\r\n");
        }
        return csv.toString();
    }

    static String cell(String value) {
        String safe = !value.isEmpty() && "=+-@\t\r".indexOf(value.charAt(0)) >= 0 ? "'" + value : value;
        return '"' + safe.replace("\"", "\"\"") + '"';
    }
}
