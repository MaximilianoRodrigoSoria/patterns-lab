package com.ar.laboratory.saga.steps;

import com.ar.laboratory.saga.engine.SagaContext;
import com.ar.laboratory.saga.engine.SagaStep;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Paso 1: reserva el pago. Compensación: reembolsa.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Component
@Order(1)
public class ReservePaymentStep implements SagaStep {

    @Override
    public String name() {
        return "payment";
    }

    @Override
    public void execute(SagaContext context) {
        if (context.shouldFailAt(name())) {
            throw new IllegalStateException("tarjeta rechazada (fallo simulado)");
        }
        context.record("Pago reservado por $%d".formatted(context.getAmount()));
    }

    @Override
    public void compensate(SagaContext context) {
        context.record("COMPENSACION: pago reembolsado por $%d".formatted(context.getAmount()));
    }
}
