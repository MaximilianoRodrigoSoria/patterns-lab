package com.ar.laboratory.rabbitmq;

import com.ar.laboratory.rabbitmq.broker.RabbitBroker;
import com.ar.laboratory.rabbitmq.broker.Topology;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifica el ruteo por binding y que consumir retira el mensaje (dequeue), a diferencia del
 * log de Kafka.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
class RabbitBrokerTest {

    private RabbitBroker broker;

    @BeforeEach
    void setup() {
        broker = new RabbitBroker();
        new Topology(broker).declare();
    }

    @Test
    void elExchangeEnrutaPorBindingYConsumirRetira() {
        // order.created va a billing + notifications
        assertThat(broker.publish("order.created", "ORD-1")).isEqualTo(2);
        // order.cancelled va solo a notifications
        assertThat(broker.publish("order.cancelled", "ORD-1")).isEqualTo(1);

        assertThat(broker.snapshot().get("billing")).hasSize(1);
        assertThat(broker.snapshot().get("notifications")).hasSize(2);

        // consumir retira (dequeue)
        assertThat(broker.consume("billing")).contains("ORD-1");
        assertThat(broker.snapshot().get("billing")).isEmpty();
    }

    @Test
    void unaRoutingKeySinBindingNoVaANingunLado() {
        assertThat(broker.publish("order.unknown", "x")).isEqualTo(0);
    }
}
