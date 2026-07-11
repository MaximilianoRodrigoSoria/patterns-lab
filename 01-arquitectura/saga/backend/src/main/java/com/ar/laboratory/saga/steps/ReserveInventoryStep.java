package com.ar.laboratory.saga.steps;

import com.ar.laboratory.saga.engine.SagaContext;
import com.ar.laboratory.saga.engine.SagaStep;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Paso 2: reserva el inventario. Compensación: libera el stock reservado.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Component
@Order(2)
public class ReserveInventoryStep implements SagaStep {

    @Override
    public String name() {
        return "inventory";
    }

    @Override
    public void execute(SagaContext context) {
        if (context.shouldFailAt(name())) {
            throw new IllegalStateException("sin stock suficiente (fallo simulado)");
        }
        context.record("Inventario reservado: %d item(s)".formatted(context.getItems()));
    }

    @Override
    public void compensate(SagaContext context) {
        context.record("COMPENSACION: inventario liberado: %d item(s)".formatted(context.getItems()));
    }
}
