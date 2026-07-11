package com.ar.laboratory.circuitbreaker;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifica que, ante fallos sostenidos, el circuito se ABRE y las llamadas caen al fallback
 * (fail-fast) en vez de seguir castigando a la dependencia.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@SpringBootTest
class CircuitBreakerTest {

    @Autowired
    private PaymentService service;
    @Autowired
    private FlakyClient client;
    @Autowired
    private CircuitBreakerRegistry registry;

    @Test
    void elCircuitoSeAbreTrasFallosSostenidos() {
        client.setFail(true);

        String last = "";
        for (int i = 0; i < 8; i++) {
            last = service.pay("ORD-" + i); // el fallback evita que se propague la excepción
        }

        assertThat(last).startsWith("FALLBACK");
        assertThat(registry.circuitBreaker("payment").getState()).isEqualTo(CircuitBreaker.State.OPEN);
    }
}
