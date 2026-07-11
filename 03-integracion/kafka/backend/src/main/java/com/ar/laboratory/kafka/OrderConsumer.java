package com.ar.laboratory.kafka;

import com.ar.laboratory.kafka.broker.Broker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Consumidor: hace polling del topic desde su offset committeado, procesa los registros nuevos
 * y avanza el offset. Cada evento se procesa <b>una sola vez</b> (mientras el offset no se
 * reinicie), como en un consumer group de Kafka.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Component
public class OrderConsumer {

    private static final Logger log = LoggerFactory.getLogger(OrderConsumer.class);

    private final Broker broker;
    private volatile long committedOffset = 0;
    private final List<String> processed = new CopyOnWriteArrayList<>();

    public OrderConsumer(Broker broker) {
        this.broker = broker;
    }

    /** Un ciclo de poll: procesa lo nuevo y commitea el offset. Devuelve cuántos procesó. */
    public synchronized int pollOnce() {
        List<Broker.TopicRecord> batch = broker.poll(OrderProducer.TOPIC, committedOffset);
        for (Broker.TopicRecord r : batch) {
            processed.add("offset=" + r.offset() + " key=" + r.key() + " value=" + r.value());
            log.info("Consumido offset {} (key {})", r.offset(), r.key());
            committedOffset = r.offset() + 1; // commit del offset
        }
        return batch.size();
    }

    @Scheduled(fixedDelay = 1000)
    public void poll() {
        pollOnce();
    }

    public List<String> processed() {
        return List.copyOf(processed);
    }

    public long committedOffset() {
        return committedOffset;
    }
}
