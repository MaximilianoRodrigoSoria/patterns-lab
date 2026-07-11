package com.ar.laboratory.kafka;

import com.ar.laboratory.kafka.broker.Broker;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifica los conceptos: publicar agrega al log con offset creciente, y el consumidor procesa
 * cada evento una sola vez (su offset avanza y no re-procesa).
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
class KafkaFlowTest {

    private final Broker broker = new Broker();
    private final OrderProducer producer = new OrderProducer(broker);
    private final OrderConsumer consumer = new OrderConsumer(broker);

    @Test
    void publicaConOffsetCrecienteYConsumeUnaSolaVez() {
        assertThat(producer.publishOrderCreated("ORD-1", 1500)).isEqualTo(0);
        assertThat(producer.publishOrderCreated("ORD-2", 900)).isEqualTo(1);

        assertThat(consumer.pollOnce()).isEqualTo(2);      // procesa los 2 nuevos
        assertThat(consumer.committedOffset()).isEqualTo(2);
        assertThat(consumer.pollOnce()).isEqualTo(0);      // no hay nada nuevo
        assertThat(consumer.processed()).hasSize(2);
    }
}
