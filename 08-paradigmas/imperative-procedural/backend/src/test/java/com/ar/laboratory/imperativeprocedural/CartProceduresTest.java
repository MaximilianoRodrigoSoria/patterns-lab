package com.ar.laboratory.imperativeprocedural;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifica el cálculo imperativo: subtotal por acumulación y las reglas de descuento/envío
 * aplicadas paso a paso.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
class CartProceduresTest {

    @Test
    void subtotalAcumulaConBucle() {
        assertThat(CartProcedures.subtotal()).isEqualTo(1100.0);
    }

    @Test
    void clienteNoVipPagaSubtotalConEnvioGratis() {
        CartProcedures.Breakdown b = CartProcedures.total(false);
        assertThat(b.discount()).isEqualTo(0.0);
        assertThat(b.shipping()).isEqualTo(0.0);   // 1100 >= 1000 → envío gratis
        assertThat(b.total()).isEqualTo(1100.0);
    }

    @Test
    void clienteVipRecibeDescuentoYCaeBajoElUmbralDeEnvio() {
        CartProcedures.Breakdown b = CartProcedures.total(true);
        assertThat(b.discount()).isEqualTo(110.0);       // 10% de 1100
        assertThat(b.afterDiscount()).isEqualTo(990.0);  // cae bajo 1000
        assertThat(b.shipping()).isEqualTo(50.0);        // por eso paga envío
        assertThat(b.total()).isEqualTo(1040.0);
    }

    @Test
    void laTrazaMuestraLosPasos() {
        assertThat(CartProcedures.trace(true)).isNotEmpty();
        assertThat(CartProcedures.trace(true).get(0)).contains("acc +=");
    }
}
