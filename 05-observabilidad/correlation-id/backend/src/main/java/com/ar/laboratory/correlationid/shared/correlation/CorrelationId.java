package com.ar.laboratory.correlationid.shared.correlation;

/**
 * Constantes del correlation-id: la clave que se usa en el MDC (Mapped Diagnostic Context)
 * y el nombre del header HTTP con el que el id entra y sale del servicio.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
public final class CorrelationId {

    /** Clave en el MDC de SLF4J/Logback. El patrón de log la imprime como %X{correlationId}. */
    public static final String MDC_KEY = "correlationId";

    /** Header HTTP estándar de facto para transportar el id entre servicios. */
    public static final String HEADER = "X-Correlation-Id";

    private CorrelationId() {
    }
}
