package com.ar.laboratory.kafka;

import com.ar.laboratory.kafka.broker.Broker;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * API de la demo.
 *
 * <pre>
 *   POST /orders?amount=1500   produce un evento OrderCreated (devuelve su offset)
 *   GET  /topic                el log del topic "orders" (offsets, keys, values)
 *   GET  /consumed             lo que procesó el consumidor y su offset committeado
 * </pre>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@RestController
public class KafkaController {

    private final OrderProducer producer;
    private final OrderConsumer consumer;
    private final Broker broker;

    public KafkaController(OrderProducer producer, OrderConsumer consumer, Broker broker) {
        this.producer = producer;
        this.consumer = consumer;
        this.broker = broker;
    }

    @PostMapping("/orders")
    public Map<String, Object> produce(@RequestParam(defaultValue = "1500") long amount) {
        String orderId = "ORD-" + UUID.randomUUID().toString().substring(0, 8);
        long offset = producer.publishOrderCreated(orderId, amount);
        return Map.of("orderId", orderId, "topic", OrderProducer.TOPIC, "offset", offset);
    }

    @GetMapping("/topic")
    public List<Broker.TopicRecord> topic() {
        return broker.log(OrderProducer.TOPIC);
    }

    @GetMapping("/consumed")
    public Map<String, Object> consumed() {
        return Map.of("committedOffset", consumer.committedOffset(), "processed", consumer.processed());
    }
}
