package com.ar.laboratory.circuitbreaker;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.stereotype.Service;

/**
 * Envuelve la llamada al cliente inestable con un Circuit Breaker. Si el circuito está abierto
 * (o la llamada falla), Resilience4j invoca el {@code fallback} en vez de propagar el error.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Service
public class PaymentService {

    private final FlakyClient client;

    public PaymentService(FlakyClient client) {
        this.client = client;
    }

    @CircuitBreaker(name = "payment", fallbackMethod = "fallback")
    public String pay(String orderId) {
        return client.charge(orderId);
    }

    /** Degradación: se usa cuando la llamada falla o el circuito está abierto. */
    @SuppressWarnings("unused")
    private String fallback(String orderId, Throwable t) {
        return "FALLBACK: pago encolado para reintento (" + orderId + ") - motivo: " + t.getClass().getSimpleName();
    }
}
