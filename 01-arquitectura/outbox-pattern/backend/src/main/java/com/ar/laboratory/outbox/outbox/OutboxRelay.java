package com.ar.laboratory.outbox.outbox;

import com.ar.laboratory.outbox.repo.OutboxRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Relay (message relay / polling publisher): periódicamente lee los mensajes de outbox no
 * publicados, los envía al broker y los marca como publicados.
 *
 * <p>Si el broker falla, el mensaje queda sin marcar y se reintenta en el próximo ciclo:
 * de ahí la garantía <b>at-least-once</b>. Los consumidores deben ser idempotentes.</p>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Component
public class OutboxRelay {

    private static final Logger log = LoggerFactory.getLogger(OutboxRelay.class);

    private final OutboxRepository outbox;
    private final EventPublisher publisher;

    public OutboxRelay(OutboxRepository outbox, EventPublisher publisher) {
        this.outbox = outbox;
        this.publisher = publisher;
    }

    @Scheduled(fixedDelayString = "${outbox.relay.delay-ms:1000}")
    @Transactional
    public void publishPending() {
        List<OutboxMessage> pending = outbox.findTop100ByPublishedFalseOrderByIdAsc();
        for (OutboxMessage message : pending) {
            try {
                publisher.publish(message);
                message.markPublished();
                outbox.save(message);
            } catch (RuntimeException ex) {
                // Broker caído: no se marca; se reintenta en el próximo ciclo (at-least-once).
                log.warn("Fallo publicando outbox #{}: {} -> se reintenta luego", message.getId(), ex.getMessage());
                break;
            }
        }
    }
}
