package com.ar.laboratory.objectoriented;

/**
 * <b>Abstracción</b>: contrato de un descuento. El carrito depende de esta interfaz, no de sus
 * implementaciones concretas. Distintos descuentos (porcentaje, monto fijo, ...) se tratan de forma
 * uniforme gracias al <b>polimorfismo</b>.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
public interface Discount {

    /** Monto a descontar sobre una base (p. ej. el subtotal). */
    double amountOn(double base);

    /** Etiqueta legible del descuento (para mostrarlo). */
    String label();
}
