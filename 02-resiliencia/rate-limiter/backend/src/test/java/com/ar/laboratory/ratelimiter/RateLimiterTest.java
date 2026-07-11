package com.ar.laboratory.ratelimiter;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifica que, al superar el límite por ventana, las llamadas extra caen al fallback
 * (rate limited) en vez de pasar.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@SpringBootTest
class RateLimiterTest {

    @Autowired
    private QuoteService service;

    @Test
    void alSuperarElLimiteLasLlamadasExtraSonRechazadas() {
        int limited = 0;
        for (int i = 0; i < 6; i++) {
            if (service.quote().startsWith("RATE_LIMITED")) {
                limited++;
            }
        }
        // con 3 permitidas por segundo, al menos una de las 6 rápidas debe ser rechazada
        assertThat(limited).isGreaterThan(0);
    }
}
