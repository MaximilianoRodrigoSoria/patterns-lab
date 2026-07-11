package com.ar.laboratory.distributedtracing;

/**
 * Span de una traza distribuida. Incluye el nombre del {@code service} que lo emitió, además de
 * los identificadores que arman el árbol ({@code traceId}, {@code spanId}, {@code parentSpanId}).
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
public record Span(
        String traceId,
        String spanId,
        String parentSpanId,
        String service,
        String name,
        long durationMs) {
}
