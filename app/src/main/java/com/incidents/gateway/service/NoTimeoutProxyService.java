package com.incidents.gateway.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import java.net.URI;
import java.net.http.*;

/**
 * BUG: HttpClient without any timeout. If downstream hangs → thread blocks forever.
 * Tomcat threads: 200. After 200 requests to hanging downstream → ALL threads blocked → 503 everything.
 */
@Service @Primary
public class NoTimeoutProxyService extends ProxyService {
    private static final Logger log = LoggerFactory.getLogger(NoTimeoutProxyService.class);
    // BUG: no connectTimeout, no request timeout
    private final HttpClient httpClient = HttpClient.newHttpClient();
    @Value("${gateway.downstream.base-url:http://localhost:8080/downstream}")
    private String baseUrl;

    @Override
    public String forward(String service, String path) {
        // BUG: downstream URL with 30s latency (simulates hung service)
        String url = baseUrl + "/" + service + "/" + path + "?latencyMs=30000";
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    // NO .timeout() — will block for 30 seconds per request
                    .GET().build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            return response.body();
        } catch (Exception e) {
            return "{\"error\":\"" + e.getMessage() + "\"}";
        }
    }
}
