package com.ar.laboratory.correlationid.shared.correlation;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

/**
 * Filtro que establece un correlation-id por request.
 *
 * <p>Flujo: al entrar la request, toma el id del header {@code X-Correlation-Id}; si no
 * viene, genera un UUID. Lo guarda en el {@link MDC} bajo la clave {@code correlationId}
 * para que TODA traza de esa request lo lleve, y lo devuelve en el header de la respuesta
 * para que el cliente pueda correlacionar. En el {@code finally} limpia el MDC (clave para
 * no filtrar el id a otra request que reutilice el mismo hilo del pool).</p>
 *
 * <p>Se ejecuta con máxima prioridad ({@code HIGHEST_PRECEDENCE}) para que el id ya esté
 * disponible cuando cualquier otro componente escriba logs.</p>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class CorrelationIdFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String correlationId = resolveCorrelationId(request);
        try {
            MDC.put(CorrelationId.MDC_KEY, correlationId);
            response.setHeader(CorrelationId.HEADER, correlationId);
            filterChain.doFilter(request, response);
        } finally {
            // Imprescindible: el hilo vuelve al pool; si no limpiamos, la próxima
            // request que lo tome heredaría este id.
            MDC.remove(CorrelationId.MDC_KEY);
        }
    }

    private String resolveCorrelationId(HttpServletRequest request) {
        String fromHeader = request.getHeader(CorrelationId.HEADER);
        if (fromHeader != null && !fromHeader.isBlank()) {
            return fromHeader.trim();
        }
        return UUID.randomUUID().toString();
    }
}
