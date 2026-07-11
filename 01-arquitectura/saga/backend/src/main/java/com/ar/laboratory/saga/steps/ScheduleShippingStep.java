package com.ar.laboratory.saga.steps;

import com.ar.laboratory.saga.engine.SagaContext;
import com.ar.laboratory.saga.engine.SagaStep;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Paso 3: agenda el envío. Compensación: cancela el envío agendado.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Component
@Order(3)
public class ScheduleShippingStep implements SagaStep {

    @Override
    public String name() {
        return "shipping";
    }

    @Override
    public void execute(SagaContext context) {
        if (context.shouldFailAt(name())) {
            throw new IllegalStateException("sin cobertura de envio (fallo simulado)");
        }
        context.record("Envio agendado para el pedido %s".formatted(context.getOrderId()));
    }

    @Override
    public void compensate(SagaContext context) {
        context.record("COMPENSACION: envio cancelado para el pedido %s".formatted(context.getOrderId()));
    }
}
