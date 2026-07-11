package com.ar.laboratory.concurrent;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifica que el paralelismo con virtual threads es más rápido que la ejecución secuencial para
 * tareas con espera de I/O, y que el contador atómico no pierde incrementos (a diferencia del
 * inseguro, que evidencia la race condition).
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
class TaskServiceTest {

    private final TaskService service = new TaskService();

    @Test
    void virtualThreadsMasRapidoQueSecuencial() {
        TaskService.Timings t = service.measure(8);
        // 8 tareas de ~200ms: secuencial ~1600ms; en paralelo, cercano a 200ms.
        assertThat(t.virtualThreadsMs()).isLessThan(t.sequentialMs());
    }

    @Test
    void contadorAtomicoNoPierdeIncrementos() {
        TaskService.RaceResult r = service.raceDemo(8, 100_000);
        assertThat(r.safeCounter()).isEqualTo(r.expected());   // atómico: correcto
        // El inseguro suele quedar por debajo del esperado (updates perdidos), nunca por encima.
        assertThat(r.unsafeCounter()).isLessThanOrEqualTo(r.expected());
    }
}
