package com.ar.laboratory.aopmetrics;

import com.ar.laboratory.aopmetrics.example.MathService;
import com.ar.laboratory.aopmetrics.shared.MetricsRegistry;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifica que el aspecto @Timed cuenta las invocaciones y registra la duracion por metodo
 * en el {@link MetricsRegistry}, sin cronometro en el codigo de negocio.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@SpringBootTest(properties = {"aop.metrics.enabled=true"})
class TimedAspectTest {

    @Autowired
    private MathService mathService;

    @Autowired
    private MetricsRegistry registry;

    @Test
    void cuentaInvocacionesYMideDuracion() {
        mathService.fibonacci(30);
        mathService.fibonacci(31);
        mathService.isPrime(1_000_003L);

        Map<String, Object> snap = registry.snapshot();
        assertThat(snap).containsKey("fibonacci").containsKey("isPrime");

        @SuppressWarnings("unchecked")
        Map<String, Object> fib = (Map<String, Object>) snap.get("fibonacci");
        assertThat((Long) fib.get("count")).isEqualTo(2L);
        assertThat((Long) fib.get("totalMillis")).isGreaterThanOrEqualTo(0L);
    }
}
