package com.ar.laboratory.resilience4j;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifica que, con la dependencia caída, la combinación reintenta y termina degradando al
 * fallback (los tres patrones actuando juntos).
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@SpringBootTest
class ResilienceCombinedTest {

    @Autowired
    private GreetService service;
    @Autowired
    private FlakyClient client;

    @Test
    void conLaDependenciaCaidaDegradaAlFallback() {
        client.setFail(true);
        String result = service.greet();
        assertThat(result).startsWith("FALLBACK");
    }

    @Test
    void conLaDependenciaOkResponde() {
        client.setFail(false);
        assertThat(service.greet()).contains("hola");
    }
}
