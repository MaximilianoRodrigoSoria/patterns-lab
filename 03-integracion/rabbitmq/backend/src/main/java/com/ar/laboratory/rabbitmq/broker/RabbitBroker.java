package com.ar.laboratory.rabbitmq.broker;

import org.springframework.stereotype.Component;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Broker en memoria estilo RabbitMQ (direct exchange): el productor publica al exchange con una
 * <b>routing key</b>; el exchange copia el mensaje a cada <b>queue</b> cuyo <b>binding</b> matchee
 * esa key. Consumir hace <b>dequeue</b> (el mensaje se retira, FIFO).
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Component
public class RabbitBroker {

    private final Map<String, Deque<String>> queues = new ConcurrentHashMap<>();
    private final Map<String, Set<String>> bindings = new ConcurrentHashMap<>(); // routingKey -> queues

    public void declareQueue(String queue) {
        queues.computeIfAbsent(queue, q -> new ArrayDeque<>());
    }

    public void bind(String routingKey, String queue) {
        declareQueue(queue);
        bindings.computeIfAbsent(routingKey, k -> ConcurrentHashMap.newKeySet()).add(queue);
    }

    /** Publica al exchange: encola el mensaje en cada queue bindeada a la routing key. */
    public synchronized int publish(String routingKey, String message) {
        Set<String> targets = bindings.getOrDefault(routingKey, Set.of());
        for (String queue : targets) {
            queues.get(queue).addLast(message);
        }
        return targets.size(); // a cuántas queues fue
    }

    /** Consume (dequeue) el primer mensaje de la queue, si hay. */
    public synchronized Optional<String> consume(String queue) {
        Deque<String> q = queues.get(queue);
        return (q == null || q.isEmpty()) ? Optional.empty() : Optional.of(q.pollFirst());
    }

    public Map<String, List<String>> snapshot() {
        Map<String, List<String>> out = new ConcurrentHashMap<>();
        queues.forEach((q, msgs) -> out.put(q, List.copyOf(msgs)));
        return out;
    }
}
