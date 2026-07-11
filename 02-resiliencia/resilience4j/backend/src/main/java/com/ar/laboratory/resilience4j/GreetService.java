package com.ar.laboratory.resilience4j;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.stereotype.Service;

/**
 * Combina los patrones sobre una misma llamada. Orden de los aspectos de Resilience4j:
 * {@code Retry} es el más externo y {@code CircuitBreaker} el interno. Es decir:
 *
 * <pre>
 *   Retry( CircuitBreaker( client.greet() ) )
 * </pre>
 *
 * <p>El circuit breaker (interno, sin fallback) lanza ante fallo o si está abierto; el retry
 * (externo) reintenta y, al agotar los intentos, cae al {@code fallback}. Así los tres actúan
 * juntos: reintentos para transitorios, apertura del circuito para fallos sostenidos y
 * degradación final.</p>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Service
public class GreetService {

    private final FlakyClient client;

    public GreetService(FlakyClient client) {
        this.client = client;
    }

    @Retry(name = "svc", fallbackMethod = "fallback")
    @CircuitBreaker(name = "svc")
    public String greet() {
        return client.greet();
    }

    @SuppressWarnings("unused")
    private String fallback(Throwable t) {
        return "FALLBACK: respuesta degradada (" + t.getClass().getSimpleName() + ")";
    }
}
