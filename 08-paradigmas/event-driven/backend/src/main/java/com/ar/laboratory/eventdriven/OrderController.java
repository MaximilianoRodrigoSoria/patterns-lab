package com.ar.laboratory.eventdriven;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/**
 * <b>Productor</b> del evento y consulta del log. {@code POST /orders} solo publica
 * {@link OrderPlacedEvent}: no sabe quién reacciona. {@code GET /events-log} muestra lo que hicieron
 * los consumidores desacoplados.
 *
 * <pre>
 *   POST /orders  {"customer":"Maxi","amountCents":15000}   publica el evento
 *   GET  /events-log                                        qué reaccionó
 * </pre>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@RestController
public class OrderController {

    private final ApplicationEventPublisher publisher;
    private final EventLog log;

    public OrderController(ApplicationEventPublisher publisher, EventLog log) {
        this.publisher = publisher;
        this.log = log;
    }

    public record CreateOrder(String customer, int amountCents) {}
    public record OrderCreated(String orderId, String customer, int amountCents, String status) {}

    @PostMapping("/orders")
    public OrderCreated placeOrder(@RequestBody CreateOrder req) {
        String orderId = "ORD-" + UUID.randomUUID().toString().substring(0, 8);
        // El productor solo ANUNCIA el hecho; no llama a facturación, stock ni notificación.
        publisher.publishEvent(new OrderPlacedEvent(orderId, req.customer(), req.amountCents()));
        return new OrderCreated(orderId, req.customer(), req.amountCents(), "PLACED");
    }

    @GetMapping("/events-log")
    public List<EventLog.Entry> eventsLog() {
        return log.all();
    }
}
