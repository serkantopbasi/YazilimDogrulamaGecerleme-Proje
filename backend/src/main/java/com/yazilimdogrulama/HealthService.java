package com.yazilimdogrulama;

/** Örnek servis: unit test için ayrı tutulmuş basit iş mantığı. */
public class HealthService {

    public String status() {
        return "{\"status\":\"UP\"}";
    }
}
