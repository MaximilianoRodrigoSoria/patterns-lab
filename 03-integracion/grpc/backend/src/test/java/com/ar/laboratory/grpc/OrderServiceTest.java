package com.ar.laboratory.grpc;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifica los dos modos del stub: unary (una respuesta) y server streaming (N respuestas por el
 * observer).
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
class OrderServiceTest {

    private final OrderService service = new OrderService();

    @Test
    void unaryDevuelveUnaOrden() {
        OrderService.Order order = service.getOrder("ORD-1");
        assertThat(order.id()).isEqualTo("ORD-1");
        assertThat(order.status()).isEqualTo("PAID");
    }

    @Test
    void serverStreamingEmiteVariasOrdenes() {
        List<OrderService.Order> collected = new ArrayList<>();
        service.listOrders("Maxi", collected::add);
        assertThat(collected).hasSize(3);
        assertThat(collected).allMatch(o -> o.customer().equals("Maxi"));
    }
}
