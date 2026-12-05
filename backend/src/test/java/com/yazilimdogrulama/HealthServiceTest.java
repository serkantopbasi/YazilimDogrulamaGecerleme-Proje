package com.yazilimdogrulama;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class HealthServiceTest {

    @Test
    void statusUpDoner() {
        assertEquals("{\"status\":\"UP\"}", new HealthService().status());
    }
}
