package com.yazilimdogrulama;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.sun.net.httpserver.HttpServer;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.junit.jupiter.api.Test;

/** Integration test: gerçek HTTP sunucusu ayağa kalkar, endpoint çağrılır. */
class HealthEndpointIT {

    @Test
    void healthEndpoint200DonerVeJsonVerir() throws Exception {
        HttpServer server = Main.createServer(0); // 0 = boş port
        server.start();
        try {
            int port = server.getAddress().getPort();
            HttpResponse<String> res = HttpClient.newHttpClient().send(
                    HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/health")).build(),
                    HttpResponse.BodyHandlers.ofString());
            assertEquals(200, res.statusCode());
            assertEquals("{\"status\":\"UP\"}", res.body());
        } finally {
            server.stop(0);
        }
    }
}
