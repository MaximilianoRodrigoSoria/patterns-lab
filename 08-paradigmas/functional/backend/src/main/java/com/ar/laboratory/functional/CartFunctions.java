package com.ar.laboratory.functional;

import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Function;

/**
 * Cálculo del carrito al <b>estilo funcional</b>: todo son <b>funciones puras</b> (mismo input →
 * mismo output, sin efectos) declaradas como {@link Function}/{@link BiFunction} y <b>compuestas</b>
 * con {@code andThen}. El subtotal se obtiene con {@code stream().map(...).reduce(...)}; no hay
 * bucles ni variables mutables.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
public final class CartFunctions {

    private CartFunctions() {
    }

    static final double VIP_RATE = 0.10;
    static final double FREE_SHIPPING_FROM = 1000.0;
    static final double SHIPPING_COST = 50.0;

    static final List<Item> SAMPLE = List.of(
            new Item("Notebook stand", 600.0, 1),
            new Item("Teclado mecánico", 350.0, 1),
            new Item("Cable USB-C", 75.0, 2));

    /** Función pura: subtotal = reduce(map(precio*cantidad)). filter descarta líneas vacías. */
    public static final Function<List<Item>, Double> SUBTOTAL = items -> items.stream()
            .filter(i -> i.qty() > 0)
            .map(i -> i.unitPrice() * i.qty())
            .reduce(0.0, Double::sum);

    /** Función pura de dos argumentos: monto de descuento según si es VIP. */
    public static final BiFunction<Double, Boolean, Double> DISCOUNT = (subtotal, vip) ->
            vip ? subtotal * VIP_RATE : 0.0;

    /** Función pura: aplica el envío por umbral (devuelve un nuevo valor, no muta nada). */
    public static final Function<Double, Double> APPLY_SHIPPING = afterDiscount ->
            afterDiscount >= FREE_SHIPPING_FROM ? afterDiscount : afterDiscount + SHIPPING_COST;

    /**
     * Compone las etapas en un pipeline: subtotal → (subtotal - descuento) → (+ envío).
     * {@code andThen} encadena funciones sin efectos secundarios.
     */
    public static Breakdown total(boolean vip) {
        double subtotal = SUBTOTAL.apply(SAMPLE);
        double discount = DISCOUNT.apply(subtotal, vip);

        Function<Double, Double> applyDiscount = s -> s - DISCOUNT.apply(s, vip);
        Function<Double, Double> pipeline = applyDiscount.andThen(APPLY_SHIPPING);

        double total = pipeline.apply(subtotal);
        double afterDiscount = subtotal - discount;
        double shipping = total - afterDiscount;
        return new Breakdown(round(subtotal), round(discount), round(afterDiscount),
                round(shipping), round(total));
    }

    /** Describe el pipeline compuesto (para enseñar la composición). */
    public static List<String> pipeline(boolean vip) {
        double subtotal = SUBTOTAL.apply(SAMPLE);
        double discount = DISCOUNT.apply(subtotal, vip);
        double afterDiscount = subtotal - discount;
        double total = APPLY_SHIPPING.apply(afterDiscount);
        return List.of(
                "SUBTOTAL(items) = map(precio*qty).reduce(+) = " + round(subtotal),
                "applyDiscount(s) = s - DISCOUNT(s, vip=" + vip + ") = " + round(afterDiscount),
                "andThen APPLY_SHIPPING(after) = " + round(total),
                "pipeline = applyDiscount.andThen(APPLY_SHIPPING) → " + round(total));
    }

    private static double round(double v) {
        return Math.round(v * 100.0) / 100.0;
    }

    public record Breakdown(double subtotal, double discount, double afterDiscount,
                            double shipping, double total) {
    }
}
