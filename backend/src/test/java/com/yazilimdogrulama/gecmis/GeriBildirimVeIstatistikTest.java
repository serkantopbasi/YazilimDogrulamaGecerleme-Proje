package com.yazilimdogrulama.gecmis;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

class GeriBildirimVeIstatistikTest {

    private final HistoryRepository history = HistoryRepository.inMemory();

    @Test
    @Tag("G-46")
    void sinirAsilincaEnEskiBildirimSilinir() {
        FeedbackRepository feedback = new FeedbackRepository(history, 2);
        feedback.save("bir", true, 10);
        feedback.save("iki\tsekme\nsatır", false, 20);
        feedback.save("üç 123456", true, 30);

        assertEquals(List.of(new FeedbackRepository.Feedback("iki sekme satır", false, 20),
                new FeedbackRepository.Feedback("üç [sayı]", true, 30)), feedback.all());
    }

    @Test
    @Tag("G-46")
    void cokUzunMetinKesilir() {
        FeedbackRepository feedback = new FeedbackRepository(history);
        feedback.save("1234a".repeat(1000), true, 0);

        assertEquals(5000, feedback.all().get(0).text().length());
    }

    @Test
    @Tag("G-48")
    void istatistikKurallariSayarVeSiralar() {
        history.save("a", "x", 45, "ORTA", List.of("R3", "R16"));
        history.save("a", "y", 15, "DUSUK", List.of("R3"));
        history.save("a", "z", 0, "DUSUK");
        history.save("b", "başkası", 30, "ORTA", List.of("R1"));

        Stats stats = history.stats("a");

        assertEquals(3, stats.total());
        assertEquals(Map.of("DUSUK", 2, "ORTA", 1), stats.levels());
        assertEquals(List.of(new Stats.RuleCount("R3", 2), new Stats.RuleCount("R16", 1)), stats.rules());
    }
}
