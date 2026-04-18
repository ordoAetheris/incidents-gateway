package com.incidents.gateway.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.*;
import java.time.Duration;

/**
 * Retrying Proxy Service — replaces clean ProxyService.
 *
 * BUG: Retry 3x without backoff, without budget.
 * If downstream returns 500: gateway retries 3 times instantly.
 * 100 clients × 3 retries = 300 requests to already-struggling downstream.
 * Downstream was at 80% capacity → 300% → crash → more retries → death spiral.
 *
 * Симптом в Grafana:
 * - Downstream RPS spikes 3x during errors
 * - Gateway error rate grows despite retries (retries make it worse)
 * - Cascading failure: downstream recovers → thundering herd of retries → crash again
 */
@Service
@Primary
public class RetryingProxyService extends ProxyService {

    private static final Logger log = LoggerFactory.getLogger(RetryingProxyService.class);
    private static final int MAX_RETRIES = 3;

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(3))
            .build();

    @Value("${gateway.downstream.base-url:http://localhost:8080/downstream}")
    private String downstreamBaseUrl;

    @Override
    public String forward(String service, String path) {
        // BUG: simulate downstream with 30% error rate for this incident
        String url = downstreamBaseUrl + "/" + service + "/" + path + "?errorPercent=30";

        for (int attempt = 1; attempt <= MAX_RETRIES; attempt++) {
            try {
                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(url))
                        .timeout(Duration.ofSeconds(5))
                        .GET()
                        .build();

                HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

                if (response.statusCode() < 500) {
                    return response.body();
                }

                // BUG: retry immediately, no backoff, no jitter
                // All clients retry at the same time → thundering herd on downstream
                log.warn("Attempt {}/{} failed for {}/{}: status {}", attempt, MAX_RETRIES, service, path, response.statusCode());

            } catch (Exception e) {
                log.warn("Attempt {}/{} failed for {}/{}: {}", attempt, MAX_RETRIES, service, path, e.getMessage());
            }
            // BUG: no Thread.sleep, no exponential backoff, no jitter
            // Retry instantly → amplify traffic 3x
        }

        return "{\"error\":\"all " + MAX_RETRIES + " retries failed\"}";
    }
}
