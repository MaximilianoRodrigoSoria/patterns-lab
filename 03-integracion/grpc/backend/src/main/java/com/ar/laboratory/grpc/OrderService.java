package com.ar.laboratory.grpc;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.function.Consumer;

/**
 * "Stub" del servicio escrito a mano (en gRPC real lo genera protoc desde {@code order.proto}).
 * Muestra los dos modos: <b>unary</b> ({@link #getOrder}) y <b>server streaming</b>
 * ({@link #listOrders}, que emite N respuestas por un callback, como un {@code StreamObserver}).
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Service
public class OrderService {

    public record Order(String id, String customer, long amountCents, String status) {
    }

    /** Unary: 1 request -> 1 response. */
    public Order getOrder(String id) {
        return new Order(id, "Maxi", 1500, "PAID");
    }

    /** Server streaming: 1 request -> N responses emitidas por el observer. */
    public void listOrders(String customer, Consumer<Order> observer) {
        List.of(
                new Order("ORD-1", customer, 1500, "PAID"),
                new Order("ORD-2", customer, 890, "SHIPPED"),
                new Order("ORD-3", customer, 4200, "PENDING")
        ).forEach(observer); // en gRPC: observer.onNext(order) por cada uno, luego onCompleted()
    }
}
