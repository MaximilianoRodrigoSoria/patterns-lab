package com.ar.laboratory.cqrs.events;

/**
 * Eventos de dominio que emite el lado de ESCRITURA y consume la proyección del lado de
 * LECTURA. Son el puente entre ambos modelos: el write model no conoce al read model,
 * solo publica hechos ocurridos.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
public final class DomainEvents {

    private DomainEvents() {
    }

    /** Se creó un producto. */
    public record ProductCreated(String id, String name, int priceCents, int stock) {
    }

    /** Cambió el stock de un producto (delta puede ser negativo). */
    public record StockAdjusted(String id, int delta, int newStock) {
    }

    /** Cambió el precio de un producto. */
    public record PriceChanged(String id, int newPriceCents) {
    }
}
