package com.ar.laboratory.objectoriented;

/**
 * Ítem del carrito con <b>comportamiento</b> propio: sabe calcular su total de línea. El estado
 * (precio, cantidad) queda <b>encapsulado</b> en el objeto, no disperso en variables sueltas.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
public record Item(String name, double unitPrice, int qty) {

    /** El objeto es responsable de su propio cálculo (tell, don't ask). */
    public double lineTotal() {
        return unitPrice * qty;
    }
}
