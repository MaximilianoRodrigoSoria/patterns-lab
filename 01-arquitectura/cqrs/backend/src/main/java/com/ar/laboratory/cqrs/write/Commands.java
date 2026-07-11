package com.ar.laboratory.cqrs.write;

/**
 * Comandos: intenciones de cambio del lado de ESCRITURA. Son imperativos ("crear",
 * "ajustar") y modelan lo que el usuario quiere hacer, no cómo se lee después.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
public final class Commands {

    private Commands() {
    }

    public record CreateProduct(String name, int priceCents, int stock) {
    }

    public record AdjustStock(String id, int delta) {
    }

    public record ChangePrice(String id, int newPriceCents) {
    }
}
