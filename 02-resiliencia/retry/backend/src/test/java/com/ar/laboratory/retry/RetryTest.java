package com.ar.laboratory.retry;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifica que el retry se recupera de fallos transitorios y que, si superan el tope de
 * intentos, cae al fallback.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@SpringBootTest
class RetryTest {

    @Autowired
    private OrderService service;
    @Autowired
    private FlakyClient client;

    @Test
    void seRecuperaTrasFallosTransitorios() {
        client.reset(2); // falla 2 veces, luego OK
        String result = service.fetch();
        assertThat(result).isEqualTo("OK en el intento 3");
    }

    @Test
    void caeAlFallbackSiSuperaElTopeDeIntentos() {
        client.reset(5); // más fallos que max-attempts (3)
        String result = service.fetch();
        assertThat(result).startsWith("FALLBACK");
    }
}
