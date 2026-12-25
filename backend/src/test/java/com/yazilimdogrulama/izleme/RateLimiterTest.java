package com.yazilimdogrulama.izleme;

import org.junit.jupiter.api.Tag;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.Test;

@Tag("G-36")
@Tag("G-12")
class RateLimiterTest {

    private final AtomicLong now = new AtomicLong(1_000);
    private final RateLimiter limiter = new RateLimiter(3, 60_000, now::get);

    @Test
    void sinirinaKadarIzinVerir() {
        assertTrue(limiter.allow("a"));
        assertTrue(limiter.allow("a"));
        assertTrue(limiter.allow("a"));
    }

    @Test
    void sinirAsilincaReddeder() {
        for (int i = 0; i < 3; i++) limiter.allow("a");
        assertFalse(limiter.allow("a"));
    }

    @Test
    void anahtarlarBirbirindenBagimsizdir() {
        for (int i = 0; i < 3; i++) limiter.allow("a");
        assertTrue(limiter.allow("b"));
    }

    @Test
    void pencereGecinceYenidenIzinVerir() {
        for (int i = 0; i < 3; i++) limiter.allow("a");
        now.addAndGet(59_999);
        assertFalse(limiter.allow("a"));
        now.addAndGet(1); // tam 60 sn
        assertTrue(limiter.allow("a"));
    }

    @Test
    void reddedilenIstekHakTuketmez() {
        for (int i = 0; i < 3; i++) limiter.allow("a");
        for (int i = 0; i < 10; i++) limiter.allow("a"); // reddedilenler
        now.addAndGet(60_000);
        assertTrue(limiter.allow("a"));
        assertTrue(limiter.allow("a"));
        assertTrue(limiter.allow("a"));
        assertFalse(limiter.allow("a"));
    }
}
