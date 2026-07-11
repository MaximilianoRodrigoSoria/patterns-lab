package com.ar.laboratory.kafka;

import com.ar.laboratory.kafka.broker.Broker;
import org.springframework.stereotype.Component;

/**
 * Productor: publica eventos "OrderCreated" al topic {@code orders} usando el orderId como key
 * (en Kafka, la key define la partición y garantiza el orden por clave).
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Component
public class OrderProducer {

    public static final String TOPIC = "orders";

    private final Broker broker;

    public OrderProducer(Broker broker) {
        this.broker = broker;
    }

    public long publishOrderCreated(String orderId, long amountCents) {
        String value = "{\"event\":\"OrderCreated\",\"orderId\":\"" + orderId + "\",\"amountCents\":" + amountCents + "}";
        return broker.publish(TOPIC, orderId, value);
    }
}
