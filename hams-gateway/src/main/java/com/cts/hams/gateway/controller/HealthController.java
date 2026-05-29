package com.cts.hams.gateway.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.Map;

/**
 * Proxies actuator health checks on behalf of the Angular admin UI.
 *
 * The frontend cannot call other service ports directly (CORS / no proxy).
 * This endpoint is reachable via /admin/health/{port} which IS in the
 * Angular proxy config (forwarded to this gateway on port 8083).
 *
 * A plain WebClient.create() is used intentionally — the auto-configured
 * WebClient.Builder in Spring Cloud Gateway carries a LoadBalancerExchangeFilterFunction
 * that is only meaningful for lb:// URIs and can interfere with direct
 * http://localhost:{port} health-check calls.
 */
@RestController
@RequestMapping("/admin/health")
public class HealthController {

    // Plain, filter-free WebClient — no load-balancer, no auth headers injected
    private final WebClient webClient = WebClient.create();

    /**
     * GET /admin/health/{port}
     * Calls http://localhost:{port}/actuator/health and returns the result.
     * Returns 503 + { "status":"DOWN" } if the service is unreachable.
     */
    @GetMapping("/{port}")
    public Mono<ResponseEntity<Map<String, Object>>> checkServiceHealth(
            @PathVariable int port) {

        String url = "http://localhost:" + port + "/actuator/health";

        return webClient.get()
                .uri(url)
                .retrieve()
                .bodyToMono(new org.springframework.core.ParameterizedTypeReference<Map<String, Object>>() {})
                .timeout(Duration.ofSeconds(5))
                .map(body -> ResponseEntity.ok(body))
                .onErrorResume(ex ->
                        Mono.just(
                                ResponseEntity
                                        .status(HttpStatus.SERVICE_UNAVAILABLE)
                                        .<Map<String, Object>>body(Map.of(
                                                "status", "DOWN",
                                                "error",  ex.getClass().getSimpleName() + ": " + ex.getMessage()
                                        ))
                        )
                );
    }
}
