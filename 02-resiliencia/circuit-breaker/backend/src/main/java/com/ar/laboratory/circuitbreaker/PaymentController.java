package com.ar.laboratory.circuitbreaker;

import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * API de la demo.
 *
 * <pre>
 *   GET  /pay/{orderId}            intenta cobrar (protegido por el circuit breaker)
 *   GET  /cb/state                 estado del circuito (CLOSED / OPEN / HALF_OPEN)
 *   POST /flaky?fail=true|false    prende/apaga la falla de la dependencia
 * </pre>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@RestController
public class PaymentController {

    private final PaymentService service;
    private final FlakyClient client;
    private final CircuitBreakerRegistry registry;

    public PaymentController(PaymentService service, FlakyClient client, CircuitBreakerRegistry registry) {
        this.service = service;
        this.client = client;
        this.registry = registry;
    }

    @GetMapping("/pay/{orderId}")
    public Map<String, String> pay(@PathVariable String orderId) {
        return Map.of("result", service.pay(orderId));
    }

    @GetMapping("/cb/state")
    public Map<String, String> state() {
        return Map.of("state", registry.circuitBreaker("payment").getState().name());
    }

    @PostMapping("/flaky")
    public Map<String, Object> flaky(@RequestParam boolean fail) {
        client.setFail(fail);
        return Map.of("fail", client.isFail());
    }
}
