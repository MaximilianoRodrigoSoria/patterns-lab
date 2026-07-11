package com.ar.laboratory.saga.engine;

import java.util.List;

/**
 * Resultado de correr la saga: si el pedido quedó CONFIRMADO o fue REVERTIDO por una
 * compensación, el paso que falló (si hubo) y la traza completa de acciones.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
public record SagaResult(String orderId, String status, String failedStep, List<String> trace) {

    public static SagaResult confirmed(SagaContext ctx) {
        return new SagaResult(ctx.getOrderId(), "CONFIRMED", null, ctx.getTrace());
    }

    public static SagaResult reverted(SagaContext ctx, String failedStep) {
        return new SagaResult(ctx.getOrderId(), "REVERTED", failedStep, ctx.getTrace());
    }
}
