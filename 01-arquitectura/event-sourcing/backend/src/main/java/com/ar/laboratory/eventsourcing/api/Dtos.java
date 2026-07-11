package com.ar.laboratory.eventsourcing.api;

/**
 * DTOs de la API de cuentas.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
public final class Dtos {

    private Dtos() {
    }

    public record OpenAccountRequest(String owner) {
    }

    public record AmountRequest(long amountCents) {
    }

    public record CreatedResponse(String id) {
    }
}
