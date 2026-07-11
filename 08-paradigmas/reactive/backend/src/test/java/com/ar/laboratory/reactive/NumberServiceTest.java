package com.ar.laboratory.reactive;

import org.junit.jupiter.api.Test;
import reactor.test.StepVerifier;

import java.time.Duration;

/**
 * Verifica los pipelines reactivos con {@link StepVerifier} y reloj virtual: sin dormir el test,
 * se avanza el tiempo y se comprueba la secuencia emitida.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
class NumberServiceTest {

    private final NumberService service = new NumberService();

    @Test
    void numbersEmiteImparesDeLosCuadrados() {
        // range(1..5) -> cuadrados 1,4,9,16,25 -> impares 1,9,25
        StepVerifier.withVirtualTime(() -> service.numbers(5, Duration.ofSeconds(1)))
                .thenAwait(Duration.ofSeconds(5))
                .expectNextMatches(e -> e.value() == 1)
                .expectNextMatches(e -> e.value() == 9)
                .expectNextMatches(e -> e.value() == 25)
                .verifyComplete();
    }

    @Test
    void computeComponeDosFuentesAsync() {
        // (3*10) + (4+5) = 30 + 9 = 39
        StepVerifier.create(service.compute(3, 4))
                .expectNextMatches(r -> r.result() == 39 && r.a() == 3 && r.b() == 4)
                .verifyComplete();
    }
}
