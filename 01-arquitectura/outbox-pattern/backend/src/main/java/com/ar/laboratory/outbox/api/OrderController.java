package com.ar.laboratory.outbox.api;

import com.ar.laboratory.outbox.app.OrderService;
import com.ar.laboratory.outbox.domain.OrderEntity;
import com.ar.laboratory.outbox.repo.OrderRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * API de pedidos. Al crear un pedido se inserta también el evento en el outbox (misma tx).
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {

    private final OrderService orderService;
    private final OrderRepository orders;

    public OrderController(OrderService orderService, OrderRepository orders) {
        this.orderService = orderService;
        this.orders = orders;
    }

    @PostMapping
    public ResponseEntity<Dtos.CreatedResponse> create(@RequestBody Dtos.CreateOrderRequest req) {
        String id = orderService.createOrder(req.customer(), req.amountCents());
        return ResponseEntity.accepted().body(new Dtos.CreatedResponse(id));
    }

    @GetMapping
    public List<OrderEntity> list() {
        return orders.findAll();
    }
}
