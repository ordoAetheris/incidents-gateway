package com.incidents.gateway.controller;

import org.springframework.web.bind.annotation.*;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Simulates downstream microservices.
 * Configurable latency and error rate via query params.
 */
@RestController
@RequestMapping("/downstream")
public class DownstreamSimulator {

    @GetMapping("/user-service/{path}")
    public Map<String, Object> userService(@PathVariable String path,
            @RequestParam(defaultValue = "20") int latencyMs,
            @RequestParam(defaultValue = "0") int errorPercent) {
        simulateWork(latencyMs, errorPercent);
        return Map.of("service", "user-service", "path", path, "data", "user-data-" + path);
    }

    @GetMapping("/order-service/{path}")
    public Map<String, Object> orderService(@PathVariable String path,
            @RequestParam(defaultValue = "30") int latencyMs,
            @RequestParam(defaultValue = "0") int errorPercent) {
        simulateWork(latencyMs, errorPercent);
        return Map.of("service", "order-service", "path", path, "data", "order-data-" + path);
    }

    @GetMapping("/product-service/{path}")
    public Map<String, Object> productService(@PathVariable String path,
            @RequestParam(defaultValue = "15") int latencyMs,
            @RequestParam(defaultValue = "0") int errorPercent) {
        simulateWork(latencyMs, errorPercent);
        return Map.of("service", "product-service", "path", path, "data", "product-data-" + path);
    }

    private void simulateWork(int latencyMs, int errorPercent) {
        try { Thread.sleep(latencyMs); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        if (ThreadLocalRandom.current().nextInt(100) < errorPercent) {
            throw new RuntimeException("Downstream error (simulated " + errorPercent + "% error rate)");
        }
    }
}
