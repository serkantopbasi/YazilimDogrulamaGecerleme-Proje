package com.yazilimdogrulama.analiz;

/** Mesajdaki bir bağlantının izlenen son durağı. */
public record Destination(String link, String finalUrl, String finalHost, boolean hostChanged, String outcome) {}
