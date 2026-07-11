package com.ar.laboratory.logicrules;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifica que el motor infiere el total encadenando reglas sobre los hechos declarados.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
class RulesEngineTest {

    private final RulesEngine engine = new RulesEngine(CartRules.rules());

    private RulesEngine.Result eval(boolean vip, double subtotal) {
        Map<String, Object> facts = new HashMap<>();
        facts.put("vip", vip);
        facts.put("subtotal", subtotal);
        return engine.run(facts);
    }

    @Test
    void clienteNoVipInfiereEnvioGratis() {
        RulesEngine.Result r = eval(false, 1100.0);
        assertThat(r.facts()).containsEntry("discountRate", 0.0);
        assertThat(r.facts()).containsEntry("freeShipping", true);
        assertThat(r.facts()).containsEntry("total", 1100.0);
        assertThat(r.firedRules()).contains("descuento-base", "envio-gratis", "calcular-total");
    }

    @Test
    void clienteVipInfiereDescuentoYEnvioPago() {
        RulesEngine.Result r = eval(true, 1100.0);
        assertThat(r.facts()).containsEntry("discountRate", 0.10);
        assertThat(r.facts()).containsEntry("discount", 110.0);
        assertThat(r.facts()).containsEntry("afterDiscount", 990.0);
        assertThat(r.facts()).containsEntry("shipping", 50.0);
        assertThat(r.facts()).containsEntry("total", 1040.0);
        assertThat(r.firedRules()).containsExactly(
                "descuento-vip", "calcular-neto", "envio-pago", "calcular-total");
    }

    @Test
    void elMotorAlcanzaUnPuntoFijo() {
        // no debe quedar en bucle: la corrida termina y deduce el total
        assertThat(eval(true, 500.0).facts()).containsKey("total");
    }
}
