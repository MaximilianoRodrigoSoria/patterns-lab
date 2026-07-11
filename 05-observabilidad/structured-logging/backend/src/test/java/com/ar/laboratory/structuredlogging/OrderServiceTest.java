package com.ar.laboratory.structuredlogging;

import org.junit.jupiter.api.Test;
import org.slf4j.MDC;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifica que la operación devuelve el userId y un traceId, y que el MDC queda limpio al
 * terminar (no debe fugar contexto entre requests).
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
class OrderServiceTest {

    private final OrderService service = new OrderService();

    @Test
    void placeOrderDevuelveResultadoYLimpiaElMdc() {
        OrderService.OrderResult result = service.placeOrder("U-42");

        assertThat(result.userId()).isEqualTo("U-42");
        assertThat(result.status()).isEqualTo("PLACED");
        assertThat(result.traceId()).isNotBlank();
        assertThat(MDC.get("traceId")).isNull(); // MDC limpio tras la operación
        assertThat(MDC.get("userId")).isNull();
    }
}
