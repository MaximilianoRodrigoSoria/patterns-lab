package com.ar.laboratory.outbox.outbox;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Broker simulado (Kafka/RabbitMQ en la vida real). Guarda en memoria lo "publicado" para
 * poder inspeccionarlo por API. Incluye una bandera para simular una caída del broker y así
 * demostrar el reintento del relay (at-least-once).
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Component
public class EventPublisher {

    private static final Logger log = LoggerFactory.getLogger(EventPublisher.class);

    private final List<PublishedEvent> published = new CopyOnWriteArrayList<>();
    private volatile boolean brokerDown = false;

    public void publish(OutboxMessage message) {
        if (brokerDown) {
            throw new IllegalStateException("broker no disponible (simulado)");
        }
        published.add(new PublishedEvent(message.getId(), message.getEventType(),
                message.getAggregateId(), message.getPayload()));
        log.info("Publicado evento {} de {} al broker", message.getEventType(), message.getAggregateId());
    }

    public List<PublishedEvent> published() {
        return List.copyOf(published);
    }

    public void setBrokerDown(boolean down) {
        this.brokerDown = down;
    }

    public boolean isBrokerDown() {
        return brokerDown;
    }

    public record PublishedEvent(Long outboxId, String eventType, String aggregateId, String payload) {
    }
}
