package com.ar.laboratory.cqrs.api;

/**
 * DTOs de entrada del lado comando y respuesta de creación.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
public final class Dtos {

    private Dtos() {
    }

    public record CreateProductRequest(String name, Integer priceCents, Integer stock) {
    }

    public record AdjustStockRequest(Integer delta) {
    }

    public record ChangePriceRequest(Integer newPriceCents) {
    }

    public record CreatedResponse(String id) {
    }
}
