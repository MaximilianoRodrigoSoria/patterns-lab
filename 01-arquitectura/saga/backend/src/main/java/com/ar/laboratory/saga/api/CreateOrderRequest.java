package com.ar.laboratory.saga.api;

/**
 * Pedido de creación. {@code failAt} es opcional y sirve para la demo: fuerza el fallo en
 * ese paso ("payment" | "inventory" | "shipping") y dispara las compensaciones.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
public record CreateOrderRequest(Integer amount, Integer items, String failAt) {

    public int amountOrDefault() {
        return amount != null ? amount : 1000;
    }

    public int itemsOrDefault() {
        return items != null ? items : 2;
    }
}
