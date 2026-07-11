package com.ar.laboratory.rabbitmq;

import com.ar.laboratory.rabbitmq.broker.RabbitBroker;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * API de la demo.
 *
 * <pre>
 *   POST /publish?routingKey=order.created&msg=hola   enruta a las queues bindeadas
 *   GET  /queues                                       contenido de cada queue
 *   POST /consume/{queue}                              saca (dequeue) un mensaje
 * </pre>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@RestController
public class RabbitController {

    private final RabbitBroker broker;

    public RabbitController(RabbitBroker broker) {
        this.broker = broker;
    }

    @PostMapping("/publish")
    public Map<String, Object> publish(@RequestParam String routingKey,
                                       @RequestParam(defaultValue = "mensaje") String msg) {
        int routedTo = broker.publish(routingKey, msg);
        return Map.of("routingKey", routingKey, "routedToQueues", routedTo);
    }

    @GetMapping("/queues")
    public Map<String, List<String>> queues() {
        return broker.snapshot();
    }

    @PostMapping("/consume/{queue}")
    public Map<String, Object> consume(@PathVariable String queue) {
        return broker.consume(queue)
                .<Map<String, Object>>map(m -> Map.of("queue", queue, "message", m))
                .orElseGet(() -> Map.of("queue", queue, "message", "<vacía>"));
    }
}
