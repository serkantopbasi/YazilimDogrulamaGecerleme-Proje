package com.yazilimdogrulama.agent;

import java.util.List;

public record ScenarioResult(Scenario scenario, int actualScore, String actualLevel,
                             List<String> actualReasons, boolean passed) {}
