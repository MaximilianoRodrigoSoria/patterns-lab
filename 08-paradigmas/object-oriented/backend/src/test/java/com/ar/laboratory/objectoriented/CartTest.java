package com.ar.laboratory.objectoriented;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifica el cálculo orientado a objetos: comportamiento de Item, polimorfismo de Discount y las
 * reglas del Cart.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
class CartTest {

    @Test
    void itemSabeSuTotalDeLinea() {
        assertThat(new Item("Cable USB-C", 75.0, 2).lineTotal()).isEqualTo(150.0);
    }

    @Test
    void descuentosSonPolimorficos() {
        Discount pct = new PercentageDiscount(0.10);
        Discount fix = new FixedDiscount(200.0);
        assertThat(pct.amountOn(1100.0)).isEqualTo(110.0);
        assertThat(fix.amountOn(1100.0)).isEqualTo(200.0);
        assertThat(fix.amountOn(150.0)).isEqualTo(150.0); // no descuenta más que la base
    }

    @Test
    void carritoNoVipPagaSubtotalConEnvioGratis() {
        Cart.Breakdown b = Cart.sample(false).breakdown();
        assertThat(b.subtotal()).isEqualTo(1100.0);
        assertThat(b.discount()).isEqualTo(0.0);
        assertThat(b.shipping()).isEqualTo(0.0);
        assertThat(b.total()).isEqualTo(1100.0);
    }

    @Test
    void carritoVipAplicaDescuentoYCaeBajoElUmbral() {
        Cart cart = Cart.sample(true);
        Cart.Breakdown b = cart.breakdown();
        assertThat(cart.discounts()).hasSize(1);
        assertThat(b.discount()).isEqualTo(110.0);
        assertThat(b.afterDiscount()).isEqualTo(990.0);
        assertThat(b.shipping()).isEqualTo(50.0);
        assertThat(b.total()).isEqualTo(1040.0);
    }

    @Test
    void carritoConVariosDescuentosLosSumaPolimorficamente() {
        Cart cart = new Cart(
                List.of(new Item("Notebook stand", 600.0, 1),
                        new Item("Teclado mecánico", 350.0, 1),
                        new Item("Cable USB-C", 75.0, 2)),
                List.of(new PercentageDiscount(0.10), new FixedDiscount(200.0)));
        assertThat(cart.totalDiscount()).isEqualTo(310.0); // 110 + 200
    }
}
