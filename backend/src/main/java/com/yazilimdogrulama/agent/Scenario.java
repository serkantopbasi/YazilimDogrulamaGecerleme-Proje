package com.yazilimdogrulama.agent;

/** LLM'in ürettiği test senaryosu: girdi metni ve beklenen sonuç. */
public record Scenario(String name, String input, String expectedLevel, Integer expectedScore) {}
