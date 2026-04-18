package com.incidents.gateway.controller;

import org.springframework.web.bind.annotation.*;
import java.util.*;

/**
 * BUG: /api/reports takes 10 seconds (heavy aggregation).
 * With Tomcat threads=10, 10 concurrent /reports → ALL threads blocked → /health also 503.
 * No bulkhead: heavy endpoint saturates shared thread pool.
 */
@RestController @RequestMapping("/api")
public class ReportController {
    @GetMapping("/reports")
    public Map<String, Object> heavyReport() {
        // Simulate heavy report: 10 seconds
        try { Thread.sleep(10_000); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        return Map.of("report", "data", "generatedIn", "10s");
    }
}
