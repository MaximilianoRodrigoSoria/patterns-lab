package com.ar.laboratory.outbox.api;

/**
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
public final class Dtos {

    private Dtos() {
    }

    public record CreateOrderRequest(String customer, long amountCents) {
    }

    public record CreatedResponse(String id) {
    }
}
