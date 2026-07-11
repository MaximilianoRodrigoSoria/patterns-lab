package com.ar.laboratory.rabbitmq.broker;

import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

/**
 * Declara la topología del broker al arrancar: las queues y sus bindings a routing keys.
 *
 * <ul>
 *   <li>{@code order.created} → queues <b>billing</b> y <b>notifications</b> (dos consumidores).</li>
 *   <li>{@code order.cancelled} → queue <b>notifications</b>.</li>
 * </ul>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Component
public class Topology {

    private final RabbitBroker broker;

    public Topology(RabbitBroker broker) {
        this.broker = broker;
    }

    @PostConstruct
    public void declare() {
        broker.bind("order.created", "billing");
        broker.bind("order.created", "notifications");
        broker.bind("order.cancelled", "notifications");
    }
}
