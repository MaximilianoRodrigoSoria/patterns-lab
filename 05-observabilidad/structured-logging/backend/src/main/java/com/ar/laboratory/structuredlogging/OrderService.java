package com.ar.laboratory.structuredlogging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * Operación de negocio que loguea en JSON estructurado. Antes de trabajar completa el <b>MDC</b>
 * con {@code traceId} y {@code userId}; cada línea de log emitida durante la request llevará esos
 * campos automáticamente (los inyecta el encoder de logback). Al terminar limpia el MDC para no
 * filtrar contexto a otra request en el mismo hilo.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Service
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    /** Resultado de la operación; el traceId es el que también aparece en cada log JSON. */
    public record OrderResult(String traceId, String userId, String status) {
    }

    public OrderResult placeOrder(String userId) {
        String traceId = UUID.randomUUID().toString().replace("-", "").substring(0, 16);
        MDC.put("traceId", traceId);
        MDC.put("userId", userId);
        try {
            log.info("order received");
            log.info("order validated");
            log.info("order placed");
            return new OrderResult(traceId, userId, "PLACED");
        } finally {
            MDC.clear(); // evita fugar contexto entre requests que reusan el hilo
        }
    }
}
