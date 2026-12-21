package com.yazilimdogrulama.izleme;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import java.util.function.LongSupplier;

/** Anahtar (ör. IP) başına, kayan pencerede en fazla N istek. Bellek içi ve iş parçacığı güvenlidir. */
public final class RateLimiter {

    private static final int MAX_KEYS = 10_000;

    private final int limit;
    private final long windowMillis;
    private final LongSupplier clock;
    private final Map<String, Deque<Long>> hits = new HashMap<>();

    public RateLimiter(int limit, long windowMillis) {
        this(limit, windowMillis, System::currentTimeMillis);
    }

    RateLimiter(int limit, long windowMillis, LongSupplier clock) {
        this.limit = limit;
        this.windowMillis = windowMillis;
        this.clock = clock;
    }

    /** İstek hakkı varsa kullanır ve true döner; sınır aşıldıysa false. */
    public synchronized boolean allow(String key) {
        long now = clock.getAsLong();
        if (hits.size() >= MAX_KEYS && !hits.containsKey(key)) hits.clear();
        Deque<Long> times = hits.computeIfAbsent(key, k -> new ArrayDeque<>());
        while (!times.isEmpty() && now - times.peekFirst() >= windowMillis) times.pollFirst();
        if (times.size() >= limit) return false;
        times.addLast(now);
        return true;
    }
}
