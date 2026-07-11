package com.ar.laboratory.saga.engine;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

/**
 * Orquestador de la saga (variante <b>orchestration</b>: un coordinador central dirige los
 * pasos, a diferencia de <i>choreography</i>, donde cada servicio reacciona a eventos).
 *
 * <p>Ejecuta los pasos en orden. Si uno falla, ejecuta las compensaciones de los pasos ya
 * completados en <b>orden inverso</b> (LIFO) y marca el pedido como REVERTIDO. Es la
 * mecánica central del patrón: consistencia eventual mediante compensaciones, sin bloquear
 * recursos con un commit distribuido.</p>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
public class SagaOrchestrator {

    private static final Logger log = LoggerFactory.getLogger(SagaOrchestrator.class);

    private final List<SagaStep> steps;

    public SagaOrchestrator(List<SagaStep> steps) {
        this.steps = steps;
    }

    public SagaResult run(SagaContext context) {
        // Pila de pasos completados: se compensan en orden inverso (el último primero).
        Deque<SagaStep> completed = new ArrayDeque<>();

        for (SagaStep step : steps) {
            try {
                log.info("[{}] ejecutando paso '{}'", context.getOrderId(), step.name());
                step.execute(context);
                completed.push(step);
            } catch (RuntimeException ex) {
                context.record("FALLO en '%s': %s".formatted(step.name(), ex.getMessage()));
                log.warn("[{}] fallo en '{}': {} -> iniciando compensacion",
                        context.getOrderId(), step.name(), ex.getMessage());
                compensate(context, completed);
                return SagaResult.reverted(context, step.name());
            }
        }
        context.record("Pedido CONFIRMADO");
        return SagaResult.confirmed(context);
    }

    private void compensate(SagaContext context, Deque<SagaStep> completed) {
        while (!completed.isEmpty()) {
            SagaStep step = completed.pop();
            try {
                step.compensate(context);
            } catch (RuntimeException ex) {
                // Una compensación no debería fallar; si lo hace, se registra y se sigue
                // compensando el resto (en real: reintentos / dead-letter / alerta).
                context.record("ERROR compensando '%s': %s".formatted(step.name(), ex.getMessage()));
                log.error("[{}] error compensando '{}'", context.getOrderId(), step.name(), ex);
            }
        }
    }
}
