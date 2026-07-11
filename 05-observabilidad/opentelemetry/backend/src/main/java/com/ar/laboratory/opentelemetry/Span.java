package com.ar.laboratory.opentelemetry;

import java.time.Instant;

/**
 * Unidad de trabajo de una traza. Espeja el modelo de OpenTelemetry: un {@code traceId}
 * compartido por toda la traza, un {@code spanId} único, y un {@code parentSpanId} (nulo en el
 * span raíz) que enlaza el span con su padre para reconstruir el árbol.
 *
 * <p>Es mutable sólo en el cierre: {@link #end()} fija el instante final y calcula la duración.</p>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
public class Span {

    private final String traceId;
    private final String spanId;
    private final String parentSpanId;
    private final String name;
    private final Instant start;
    private Instant end;

    Span(String traceId, String spanId, String parentSpanId, String name) {
        this.traceId = traceId;
        this.spanId = spanId;
        this.parentSpanId = parentSpanId;
        this.name = name;
        this.start = Instant.now();
    }

    /** Cierra el span: fija el instante final. Idempotente-ish: sólo el primer cierre cuenta. */
    void end() {
        if (this.end == null) {
            this.end = Instant.now();
        }
    }

    public String getTraceId() {
        return traceId;
    }

    public String getSpanId() {
        return spanId;
    }

    public String getParentSpanId() {
        return parentSpanId;
    }

    public String getName() {
        return name;
    }

    public long getStartEpochMs() {
        return start.toEpochMilli();
    }

    public Long getEndEpochMs() {
        return end == null ? null : end.toEpochMilli();
    }

    /** Duración en milisegundos; -1 si el span sigue abierto. */
    public long getDurationMs() {
        return end == null ? -1 : (end.toEpochMilli() - start.toEpochMilli());
    }

    public boolean isRoot() {
        return parentSpanId == null;
    }
}
