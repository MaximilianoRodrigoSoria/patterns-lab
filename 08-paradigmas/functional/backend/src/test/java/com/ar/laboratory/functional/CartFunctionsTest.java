package com.ar.laboratory.functional;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifica las funciones puras del carrito: subtotal por reduce, descuento y composición del
 * pipeline. Al ser puras, mismo input → mismo output.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
class CartFunctionsTest {

    @Test
    void subtotalConMapReduce() {
        assertThat(CartFunctions.SUBTOTAL.apply(CartFunctions.SAMPLE)).isEqualTo(1100.0);
    }

    @Test
    void discountEsPuroYDependeDeVip() {
        assertThat(CartFunctions.DISCOUNT.apply(1100.0, false)).isEqualTo(0.0);
        assertThat(CartFunctions.DISCOUNT.apply(1100.0, true)).isEqualTo(110.0);
        // pura: repetir con el mismo input da el mismo output
        assertThat(CartFunctions.DISCOUNT.apply(1100.0, true)).isEqualTo(110.0);
    }

    @Test
    void applyShippingPorUmbral() {
        assertThat(CartFunctions.APPLY_SHIPPING.apply(1100.0)).isEqualTo(1100.0); // gratis
        assertThat(CartFunctions.APPLY_SHIPPING.apply(990.0)).isEqualTo(1040.0);  // + envío
    }

    @Test
    void totalNoVip() {
        CartFunctions.Breakdown b = CartFunctions.total(false);
        assertThat(b.total()).isEqualTo(1100.0);
        assertThat(b.shipping()).isEqualTo(0.0);
    }

    @Test
    void totalVipComponeElPipeline() {
        CartFunctions.Breakdown b = CartFunctions.total(true);
        assertThat(b.discount()).isEqualTo(110.0);
        assertThat(b.afterDiscount()).isEqualTo(990.0);
        assertThat(b.shipping()).isEqualTo(50.0);
        assertThat(b.total()).isEqualTo(1040.0);
    }

    @Test
    void pipelineDescribeLaComposicion() {
        List<String> steps = CartFunctions.pipeline(true);
        assertThat(steps).anyMatch(s -> s.contains("andThen"));
    }
}
