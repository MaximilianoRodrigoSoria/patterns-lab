package com.ar.laboratory.opentelemetry;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifica el modelo de spans: el hijo comparte el traceId del padre y lo referencia por
 * parentSpanId; el span raíz no tiene padre.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
class InMemoryTracerTest {

    private final InMemoryTracer tracer = new InMemoryTracer();

    @Test
    void elHijoHeredaElTraceIdYReferenciaAlPadre() {
        Span parent = tracer.startSpan("handle-work");
        Span child = tracer.startSpan("db-query");
        tracer.endSpan(child);
        tracer.endSpan(parent);

        assertThat(parent.isRoot()).isTrue();
        assertThat(parent.getParentSpanId()).isNull();
        assertThat(child.getTraceId()).isEqualTo(parent.getTraceId());
        assertThat(child.getParentSpanId()).isEqualTo(parent.getSpanId());
        assertThat(child.getDurationMs()).isGreaterThanOrEqualTo(0);
    }

    @Test
    void elTracerRegistraLosSpansCerrados() {
        Span span = tracer.startSpan("solo");
        tracer.endSpan(span);
        assertThat(tracer.finishedSpans()).extracting(Span::getName).contains("solo");
    }
}
