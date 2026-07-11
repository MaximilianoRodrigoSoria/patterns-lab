package com.ar.laboratory.objectoriented;

/**
 * Descuento de <b>monto fijo</b> (p. ej. cupón de $200). Otra implementación de {@link Discount}:
 * el carrito la usa igual que a cualquier otro descuento (polimorfismo). Nunca descuenta más que la
 * base disponible.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
public class FixedDiscount implements Discount {

    private final double amount;

    public FixedDiscount(double amount) {
        this.amount = amount;
    }

    @Override
    public double amountOn(double base) {
        return Math.min(amount, base);
    }

    @Override
    public String label() {
        return "Cupón fijo $" + amount;
    }
}
