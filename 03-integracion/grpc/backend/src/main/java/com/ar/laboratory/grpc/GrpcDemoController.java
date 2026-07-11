package com.ar.laboratory.grpc;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

/**
 * Fachada REST para invocar el stub en la demo (en producción el cliente hablaría gRPC/HTTP2).
 *
 * <pre>
 *   GET /grpc/order/{id}          unary (GetOrder)
 *   GET /grpc/orders?customer=..  server streaming (ListOrders) → colectado a una lista
 * </pre>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@RestController
public class GrpcDemoController {

    private final OrderService service;

    public GrpcDemoController(OrderService service) {
        this.service = service;
    }

    @GetMapping("/grpc/order/{id}")
    public OrderService.Order getOrder(@PathVariable String id) {
        return service.getOrder(id);
    }

    @GetMapping("/grpc/orders")
    public List<OrderService.Order> listOrders(@RequestParam(defaultValue = "Maxi") String customer) {
        List<OrderService.Order> collected = new ArrayList<>();
        service.listOrders(customer, collected::add); // consume el "stream"
        return collected;
    }
}
