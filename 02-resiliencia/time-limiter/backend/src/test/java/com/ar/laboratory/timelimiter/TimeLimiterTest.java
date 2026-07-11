package com.ar.laboratory.timelimiter;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifica que una operación dentro del límite responde OK y que una que lo excede cae al
 * fallback de TIMEOUT.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@SpringBootTest
class TimeLimiterTest {

    @Autowired
    private SlowService service;

    @Test
    void dentroDelLimiteResponde() throws Exception {
        assertThat(service.call(200).get()).startsWith("OK");
    }

    @Test
    void alExcederElLimiteCaeAlTimeout() throws Exception {
        assertThat(service.call(1500).get()).startsWith("TIMEOUT");
    }
}
