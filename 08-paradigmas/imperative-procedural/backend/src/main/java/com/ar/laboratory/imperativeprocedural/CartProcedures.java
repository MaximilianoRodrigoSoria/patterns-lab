package com.ar.laboratory.imperativeprocedural;

import java.util.ArrayList;
import java.util.List;

/**
 * Procedimientos que calculan el total del carrito al <b>estilo imperativo</b>: métodos estáticos
 * que recorren arreglos con bucles {@code for}, acumulan en <b>variables temporales</b> y mutan un
 * resultado paso a paso. No hay objetos con comportamiento ni funciones puras compuestas: hay una
 * receta de instrucciones ejecutadas en orden.
 *
 * <p>El carrito se modela con <b>arreglos paralelos</b> (nombres, precios, cantidades), la forma
 * más "cruda" y procedural de representar datos.</p>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
public final class CartProcedures {

    private CartProcedures() {
    }

    // --- "Base de datos" del carrito, como arreglos paralelos (estilo procedural clásico) ---
    static final String[] NAMES  = {"Notebook stand", "Teclado mecánico", "Cable USB-C"};
    static final double[] PRICES = {600.0, 350.0, 75.0};
    static final int[]    QTYS   = {1, 1, 2};

    static final double VIP_RATE = 0.10;          // 10% para clientes VIP
    static final double FREE_SHIPPING_FROM = 1000.0;
    static final double SHIPPING_COST = 50.0;

    /** Suma precio*cantidad recorriendo los arreglos con un bucle y un acumulador. */
    public static double subtotal() {
        double acc = 0.0;                          // variable temporal que se muta
        for (int i = 0; i < NAMES.length; i++) {   // bucle explícito con índice
            acc = acc + PRICES[i] * QTYS[i];       // acumulación paso a paso
        }
        return acc;
    }

    /**
     * Calcula el total mutando estado paso a paso: subtotal → descuento → envío → total.
     * Devuelve un desglose con los valores intermedios.
     */
    public static Breakdown total(boolean vip) {
        double subtotal = subtotal();

        double discount = 0.0;                     // se decide con un if imperativo
        if (vip) {
            discount = subtotal * VIP_RATE;
        }

        double afterDiscount = subtotal - discount;

        double shipping = SHIPPING_COST;           // por defecto se cobra
        if (afterDiscount >= FREE_SHIPPING_FROM) { // envío gratis por umbral
            shipping = 0.0;
        }

        double total = afterDiscount + shipping;
        return new Breakdown(round(subtotal), round(discount), round(afterDiscount),
                round(shipping), round(total));
    }

    /** Devuelve la traza de pasos (para enseñar la mutación de estado). */
    public static List<String> trace(boolean vip) {
        List<String> steps = new ArrayList<>();
        double acc = 0.0;
        for (int i = 0; i < NAMES.length; i++) {
            double line = PRICES[i] * QTYS[i];
            acc = acc + line;
            steps.add("acc += " + NAMES[i] + " (" + PRICES[i] + " x " + QTYS[i] + ") = " + round(acc));
        }
        double discount = vip ? acc * VIP_RATE : 0.0;
        steps.add("descuento (vip=" + vip + ") = " + round(discount));
        double afterDiscount = acc - discount;
        steps.add("afterDiscount = " + round(afterDiscount));
        double shipping = afterDiscount >= FREE_SHIPPING_FROM ? 0.0 : SHIPPING_COST;
        steps.add("envío (umbral " + FREE_SHIPPING_FROM + ") = " + round(shipping));
        steps.add("total = " + round(afterDiscount + shipping));
        return steps;
    }

    private static double round(double v) {
        return Math.round(v * 100.0) / 100.0;
    }

    /** Desglose del cálculo (valores intermedios y total). */
    public record Breakdown(double subtotal, double discount, double afterDiscount,
                            double shipping, double total) {
    }
}
