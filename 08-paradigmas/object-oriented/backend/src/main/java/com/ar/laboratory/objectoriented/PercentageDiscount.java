package com.ar.laboratory.objectoriented;

/**
 * Descuento porcentual (p. ej. 10% para clientes VIP). <b>Encapsula</b> su tasa y <b>hereda</b> el
 * contrato de {@link Discount}.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
public class PercentageDiscount implements Discount {

    private final double rate;   // estado encapsulado (0.10 = 10%)

    public PercentageDiscount(double rate) {
        this.rate = rate;
    }

    @Override
    public double amountOn(double base) {
        return base * rate;
    }

    @Override
    public String label() {
        return "Descuento " + (int) (rate * 100) + "%";
    }
}
