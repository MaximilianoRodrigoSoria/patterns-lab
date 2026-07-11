package com.ar.laboratory.objectoriented;

import java.util.ArrayList;
import java.util.List;

/**
 * Objeto <b>Cart</b> con comportamiento: encapsula sus ítems y su lista de descuentos, y sabe
 * calcular su total. Aplica los descuentos de forma <b>polimórfica</b> (recorre {@code List&lt;Discount&gt;}
 * sin conocer el tipo concreto de cada uno) y decide el envío por una regla de umbral.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
public class Cart {

    private static final double FREE_SHIPPING_FROM = 1000.0;
    private static final double SHIPPING_COST = 50.0;

    private final List<Item> items;         // estado encapsulado
    private final List<Discount> discounts;

    public Cart(List<Item> items, List<Discount> discounts) {
        this.items = List.copyOf(items);
        this.discounts = List.copyOf(discounts);
    }

    /** Carrito de ejemplo (subtotal 1100). Con VIP se agrega el descuento del 10%. */
    public static Cart sample(boolean vip) {
        List<Item> items = List.of(
                new Item("Notebook stand", 600.0, 1),
                new Item("Teclado mecánico", 350.0, 1),
                new Item("Cable USB-C", 75.0, 2));
        List<Discount> discounts = new ArrayList<>();
        if (vip) {
            discounts.add(new PercentageDiscount(0.10));
        }
        return new Cart(items, discounts);
    }

    public double subtotal() {
        double sum = 0.0;
        for (Item item : items) {
            sum += item.lineTotal();   // cada ítem sabe su total
        }
        return sum;
    }

    /** Suma polimórfica: cada Discount responde amountOn() según su propia clase. */
    public double totalDiscount() {
        double base = subtotal();
        double sum = 0.0;
        for (Discount d : discounts) {
            sum += d.amountOn(base);
        }
        return sum;
    }

    public double afterDiscount() {
        return subtotal() - totalDiscount();
    }

    public double shipping() {
        return afterDiscount() >= FREE_SHIPPING_FROM ? 0.0 : SHIPPING_COST;
    }

    public double total() {
        return afterDiscount() + shipping();
    }

    public List<Discount> discounts() {
        return discounts;
    }

    public Breakdown breakdown() {
        return new Breakdown(round(subtotal()), round(totalDiscount()), round(afterDiscount()),
                round(shipping()), round(total()));
    }

    private static double round(double v) {
        return Math.round(v * 100.0) / 100.0;
    }

    public record Breakdown(double subtotal, double discount, double afterDiscount,
                            double shipping, double total) {
    }
}
