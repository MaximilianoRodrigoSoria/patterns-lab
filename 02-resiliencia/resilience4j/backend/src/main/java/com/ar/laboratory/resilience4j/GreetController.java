package com.ar.laboratory.resilience4j;

import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * API de la demo combinada.
 *
 * <pre>
 *   GET  /greet                    llama con retry + circuit breaker + fallback
 *   GET  /cb/state                 estado del circuito
 *   POST /flaky?fail=true|false    rompe/recupera la dependencia
 * </pre>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@RestController
public class GreetController {

    private final GreetService service;
    private final FlakyClient client;
    private final CircuitBreakerRegistry registry;

    public GreetController(GreetService service, FlakyClient client, CircuitBreakerRegistry registry) {
        this.service = service;
        this.client = client;
        this.registry = registry;
    }

    @GetMapping("/greet")
    public Map<String, String> greet() {
        return Map.of("result", service.greet());
    }

    @GetMapping("/cb/state")
    public Map<String, String> state() {
        return Map.of("state", registry.circuitBreaker("svc").getState().name());
    }

    @PostMapping("/flaky")
    public Map<String, Object> flaky(@RequestParam boolean fail) {
        client.setFail(fail);
        return Map.of("fail", client.isFail());
    }
}
