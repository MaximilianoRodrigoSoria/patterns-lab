package com.ar.laboratory.metrics;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifica que el counter y el timer se actualizan al ejecutar checkouts, usando un
 * SimpleMeterRegistry (sin levantar el contexto de Spring).
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
class CheckoutServiceTest {

    private final MeterRegistry registry = new SimpleMeterRegistry();
    private final CheckoutService service = new CheckoutService(registry);

    @Test
    void elCounterYElTimerSeActualizan() {
        service.checkout();
        service.checkout();

        assertThat(registry.get("orders.placed.total").counter().count()).isEqualTo(2.0);
        assertThat(registry.get("orders.processing.time").timer().count()).isEqualTo(2L);
        assertThat(registry.get("orders.inflight").gauge().value()).isEqualTo(0.0); // ya terminaron
    }
}
