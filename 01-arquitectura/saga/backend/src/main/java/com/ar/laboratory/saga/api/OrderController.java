package com.ar.laboratory.saga.api;

import com.ar.laboratory.saga.engine.SagaContext;
import com.ar.laboratory.saga.engine.SagaOrchestrator;
import com.ar.laboratory.saga.engine.SagaResult;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/**
 * Punto de entrada de la saga de creación de pedido.
 *
 * <p>Ejemplos:
 * <pre>
 *   # caso feliz (payment -> inventory -> shipping, CONFIRMED)
 *   curl -X POST localhost:8080/api/v1/orders -H 'Content-Type: application/json' \
 *        -d '{"amount":1500,"items":3}'
 *
 *   # fallo en inventory -> compensa payment, resultado REVERTED
 *   curl -X POST localhost:8080/api/v1/orders -H 'Content-Type: application/json' \
 *        -d '{"amount":1500,"items":3,"failAt":"inventory"}'
 * </pre>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@RestController
public class OrderController {

    private final SagaOrchestrator orchestrator;

    public OrderController(SagaOrchestrator orchestrator) {
        this.orchestrator = orchestrator;
    }

    @PostMapping("/api/v1/orders")
    public SagaResult createOrder(@RequestBody(required = false) CreateOrderRequest request) {
        CreateOrderRequest req = request != null ? request : new CreateOrderRequest(null, null, null);
        String orderId = "ORD-" + UUID.randomUUID().toString().substring(0, 8);
        SagaContext context = new SagaContext(orderId, req.amountOrDefault(), req.itemsOrDefault(), req.failAt());
        return orchestrator.run(context);
    }
}
