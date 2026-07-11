package com.ar.laboratory.logicrules;

import java.util.List;
import java.util.Map;

/**
 * <b>Base de reglas</b> del carrito, declarada como datos. Cada regla dice QUÉ concluir ante cierta
 * condición; el {@link RulesEngine} las encadena para deducir el total. Reglas de negocio:
 * <ul>
 *   <li>Si el cliente es VIP → 10% de descuento (si no, 0%).</li>
 *   <li>Del descuento se deriva el neto ({@code afterDiscount}).</li>
 *   <li>Si el neto ≥ 1000 → envío gratis; si no → envío $50.</li>
 *   <li>Total = neto + envío.</li>
 * </ul>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
public final class CartRules {

    private CartRules() {
    }

    static final double VIP_RATE = 0.10;
    static final double FREE_SHIPPING_FROM = 1000.0;
    static final double SHIPPING_COST = 50.0;

    private static boolean has(Map<String, Object> f, String key) {
        return f.containsKey(key);
    }

    private static double num(Map<String, Object> f, String key) {
        return ((Number) f.get(key)).doubleValue();
    }

    public static List<Rule> rules() {
        return List.of(
                new Rule("descuento-vip",
                        "Si el cliente es VIP entonces descuentoRate = 10%",
                        f -> Boolean.TRUE.equals(f.get("vip")) && !has(f, "discountRate"),
                        f -> f.put("discountRate", VIP_RATE)),

                new Rule("descuento-base",
                        "Si el cliente NO es VIP entonces descuentoRate = 0%",
                        f -> !Boolean.TRUE.equals(f.get("vip")) && !has(f, "discountRate"),
                        f -> f.put("discountRate", 0.0)),

                new Rule("calcular-neto",
                        "Con descuentoRate y subtotal, derivar descuento y neto",
                        f -> has(f, "discountRate") && has(f, "subtotal") && !has(f, "afterDiscount"),
                        f -> {
                            double subtotal = num(f, "subtotal");
                            double rate = num(f, "discountRate");
                            double discount = round(subtotal * rate);
                            f.put("discount", discount);
                            f.put("afterDiscount", round(subtotal - discount));
                        }),

                new Rule("envio-gratis",
                        "Si el neto >= 1000 entonces envío gratis",
                        f -> has(f, "afterDiscount") && !has(f, "shipping")
                                && num(f, "afterDiscount") >= FREE_SHIPPING_FROM,
                        f -> {
                            f.put("shipping", 0.0);
                            f.put("freeShipping", true);
                        }),

                new Rule("envio-pago",
                        "Si el neto < 1000 entonces envío = $50",
                        f -> has(f, "afterDiscount") && !has(f, "shipping")
                                && num(f, "afterDiscount") < FREE_SHIPPING_FROM,
                        f -> {
                            f.put("shipping", SHIPPING_COST);
                            f.put("freeShipping", false);
                        }),

                new Rule("calcular-total",
                        "Total = neto + envío",
                        f -> has(f, "afterDiscount") && has(f, "shipping") && !has(f, "total"),
                        f -> f.put("total", round(num(f, "afterDiscount") + num(f, "shipping")))));
    }

    private static double round(double v) {
        return Math.round(v * 100.0) / 100.0;
    }
}
