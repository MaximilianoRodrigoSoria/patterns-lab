package com.ar.laboratory.distributedtracing;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifica la propagación: el span de ServiceB comparte el traceId de ServiceA y lo referencia
 * como padre. Ambos spans forman una única traza distribuida.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
class DistributedTraceTest {

    private final ServiceA serviceA = new ServiceA(new ServiceB());

    @Test
    void elTraceIdSePropagaDeAAB() {
        List<Span> spans = serviceA.handleRequest();

        Span spanA = spans.get(0);
        Span spanB = spans.get(1);

        assertThat(spanA.service()).isEqualTo("service-a");
        assertThat(spanA.parentSpanId()).isNull();
        assertThat(spanB.service()).isEqualTo("service-b");
        assertThat(spanB.traceId()).isEqualTo(spanA.traceId());   // misma traza
        assertThat(spanB.parentSpanId()).isEqualTo(spanA.spanId()); // B es hijo de A
    }
}
