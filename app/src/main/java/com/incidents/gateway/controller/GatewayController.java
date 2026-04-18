package com.incidents.gateway.controller;

import com.incidents.gateway.service.ProxyService;
import org.springframework.web.bind.annotation.*;
import java.util.*;

/**
 * API Gateway — routes requests to downstream services.
 */
@RestController
@RequestMapping("/api")
public class GatewayController {

    private final ProxyService proxyService;

    public GatewayController(ProxyService proxyService) {
        this.proxyService = proxyService;
    }

    @GetMapping("/users/{path}")
    public String users(@PathVariable String path) {
        return proxyService.forward("user-service", path);
    }

    @GetMapping("/orders/{path}")
    public String orders(@PathVariable String path) {
        return proxyService.forward("order-service", path);
    }

    @GetMapping("/products/{path}")
    public String products(@PathVariable String path) {
        return proxyService.forward("product-service", path);
    }

    @GetMapping("/aggregate")
    public Map<String, String> aggregate() {
        String users = proxyService.forward("user-service", "all");
        String orders = proxyService.forward("order-service", "recent");
        String products = proxyService.forward("product-service", "featured");
        return Map.of("users", users, "orders", orders, "products", products);
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "UP", "service", "gateway");
    }
}
