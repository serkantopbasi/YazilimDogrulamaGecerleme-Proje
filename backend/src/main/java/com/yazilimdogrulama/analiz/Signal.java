package com.yazilimdogrulama.analiz;

/** Eşleşen bir kuralın sonuca katkısı. */
public record Signal(String id, String reason, int points) {}
