package com.yazilimdogrulama.agent;

import java.util.List;

public record ScenarioResult(Scenario scenario, int actualScore, String actualLevel,
                             List<String> actualReasons, boolean passed, boolean wrongExpectation) {

    public ScenarioResult {
        actualReasons = List.copyOf(actualReasons);
    }

    public ScenarioResult(Scenario scenario, int actualScore, String actualLevel, List<String> actualReasons,
            boolean passed) {
        this(scenario, actualScore, actualLevel, actualReasons, passed, false);
    }

    /** Uygulama hatası sayılan sonuç: kaldı ve ikinci bağımsız hesap da beklentiyi düzeltmedi. */
    public boolean failed() {
        return !passed && !wrongExpectation;
    }

    ScenarioResult asWrongExpectation() {
        return new ScenarioResult(scenario, actualScore, actualLevel, actualReasons, passed, true);
    }
}
