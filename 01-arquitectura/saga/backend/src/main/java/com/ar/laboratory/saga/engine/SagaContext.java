package com.ar.laboratory.saga.engine;

import java.util.ArrayList;
import java.util.List;

/**
 * Estado compartido que atraviesa toda la saga: los datos del pedido, el punto de fallo
 * simulado y la traza de acciones (ejecuciones y compensaciones) que se devuelve al cliente.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
public class SagaContext {

    private final String orderId;
    private final int amount;
    private final int items;
    /** Nombre del paso donde se fuerza un fallo para demostrar la compensación (o null). */
    private final String failAt;

    private final List<String> trace = new ArrayList<>();

    public SagaContext(String orderId, int amount, int items, String failAt) {
        this.orderId = orderId;
        this.amount = amount;
        this.items = items;
        this.failAt = failAt;
    }

    public String getOrderId() {
        return orderId;
    }

    public int getAmount() {
        return amount;
    }

    public int getItems() {
        return items;
    }

    public boolean shouldFailAt(String stepName) {
        return failAt != null && failAt.equalsIgnoreCase(stepName);
    }

    public void record(String message) {
        trace.add(message);
    }

    public List<String> getTrace() {
        return List.copyOf(trace);
    }
}
