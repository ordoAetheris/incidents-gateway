package com.incidents.gateway.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.*;
import java.time.Duration;

/**
 * Proxy Service — routes API requests to downstream microservices.
 * Clean version: with timeouts, proper error handling.
 */
@Service
public class ProxyService {

    private static final Logger log = LoggerFactory.getLogger(ProxyService.class);

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(3))
            .build();

    @Value("${gateway.downstream.base-url:http://localhost:8080/downstream}")
    private String downstreamBaseUrl;

    public String forward(String service, String path) {
        String url = downstreamBaseUrl + "/" + service + "/" + path;
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(5))
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() >= 500) {
                log.warn("Downstream {} returned {}", service, response.statusCode());
                return "{\"error\":\"downstream error\",\"status\":" + response.statusCode() + "}";
            }
            return response.body();

        } catch (Exception e) {
            log.error("Downstream {} failed: {}", service, e.getMessage());
            return "{\"error\":\"" + e.getMessage() + "\"}";
        }
    }
}
