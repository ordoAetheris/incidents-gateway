package com.incidents.gateway.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import java.net.URI;
import java.net.http.*;
import java.time.Duration;
import java.util.*;

/**
 * BUG: Death spiral — retry on timeout with no budget.
 * Downstream slow (2s) → timeout (1s) → retry 3x → 3x traffic → downstream slower → more timeouts.
 * Plus: each retry allocates large buffer (GC pressure) → GC pause → more timeouts.
 */
@Service @Primary
public class DeathSpiralProxyService extends ProxyService {
    private static final Logger log = LoggerFactory.getLogger(DeathSpiralProxyService.class);
    private final HttpClient httpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(2)).build();
    @Value("${gateway.downstream.base-url:http://localhost:8080/downstream}")
    private String baseUrl;

    @Override
    public String forward(String service, String path) {
        String url = baseUrl + "/" + service + "/" + path + "?latencyMs=2000&errorPercent=30";
        for (int attempt = 1; attempt <= 3; attempt++) {
            try {
                // BUG: allocate 1MB buffer per retry (GC pressure)
                byte[] buffer = new byte[1024 * 1024];
                Arrays.fill(buffer, (byte) attempt);

                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(url))
                        .timeout(Duration.ofSeconds(1)) // 1s timeout < 2s downstream latency = always timeout!
                        .GET().build();
                HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
                if (response.statusCode() < 500) return response.body();
                log.warn("Attempt {}/3 failed: status {}", attempt, response.statusCode());
            } catch (Exception e) {
                log.warn("Attempt {}/3 timeout: {}", attempt, e.getMessage());
            }
            // No backoff, no jitter
        }
        return "{\"error\":\"death spiral — all retries failed\"}";
    }
}
