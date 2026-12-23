package com.yazilimdogrulama;

import com.yazilimdogrulama.analiz.AnalysisResult;
import com.yazilimdogrulama.analiz.Destination;
import com.yazilimdogrulama.analiz.RiskAnalyzer;
import com.yazilimdogrulama.analiz.Signal;
import com.yazilimdogrulama.izleme.LinkTracer;
import com.yazilimdogrulama.izleme.TraceResult;
import com.yazilimdogrulama.izleme.UrlGuard.UnsafeUrlException;
import com.fasterxml.jackson.annotation.JsonUnwrapped;
import java.util.ArrayList;
import java.util.List;

/**
 * "Bağlantıların hedefini de kontrol et" sonucu: mesaj analizi + izlenen hedefler. Bir bağlantı başka bir alan adına
 * yönlendiriyor ve o hedef şüpheliyse (R4 veya R10) puana R12 eklenir.
 */
record LinkedAnalysis(@JsonUnwrapped AnalysisResult analysis, List<Destination> destinations) {

    static final int MAX_LINKS = 3;
    static final Signal HIDDEN_TARGET = new Signal("R12", "Bağlantı şüpheli bir hedefe yönlendiriyor", 30);

    static LinkedAnalysis of(AnalysisResult base, LinkTracer tracer) {
        List<Destination> destinations = new ArrayList<>();
        boolean hidden = false;
        for (String link : base.links().stream().limit(MAX_LINKS).toList()) {
            try {
                TraceResult t = tracer.trace(link);
                destinations.add(new Destination(link, t.finalUrl(), t.finalHost(), t.hostChanged(), t.outcome()));
                hidden |= t.hostChanged() && RiskAnalyzer.isRiskyAddress(t.finalUrl());
            } catch (UnsafeUrlException e) {
                destinations.add(new Destination(link, link, "", false, "GUVENSIZ"));
            }
        }
        return new LinkedAnalysis(hidden ? base.withSignal(HIDDEN_TARGET) : base, destinations);
    }
}
