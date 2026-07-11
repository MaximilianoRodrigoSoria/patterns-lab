package com.ar.laboratory.distributedtracing;

/**
 * Contexto de traza que viaja entre servicios. En HTTP real se serializa en headers
 * (por ejemplo {@code traceparent} del estándar W3C Trace Context); aquí se pasa como objeto
 * para dejar el concepto explícito.
 *
 * @param traceId      identificador de la traza completa (compartido por todos los spans).
 * @param parentSpanId spanId del emisor, que el receptor toma como padre.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
public record TraceContext(String traceId, String parentSpanId) {

    public static final String TRACE_ID_HEADER = "X-Trace-Id";
    public static final String PARENT_SPAN_HEADER = "X-Parent-Span-Id";
}
