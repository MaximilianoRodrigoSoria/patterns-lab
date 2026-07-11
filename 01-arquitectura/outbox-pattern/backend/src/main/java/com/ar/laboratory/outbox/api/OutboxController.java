package com.ar.laboratory.outbox.api;

import com.ar.laboratory.outbox.outbox.EventPublisher;
import com.ar.laboratory.outbox.outbox.OutboxMessage;
import com.ar.laboratory.outbox.repo.OutboxRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * Endpoints de observación del outbox y del broker simulado.
 *
 * <pre>
 *   GET  /api/v1/outbox              mensajes del outbox (con su flag published)
 *   GET  /api/v1/published          eventos ya publicados por el relay
 *   POST /api/v1/broker/down?value  simula caída/recuperación del broker (demo de reintento)
 * </pre>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@RestController
public class OutboxController {

    private final OutboxRepository outbox;
    private final EventPublisher publisher;

    public OutboxController(OutboxRepository outbox, EventPublisher publisher) {
        this.outbox = outbox;
        this.publisher = publisher;
    }

    @GetMapping("/api/v1/outbox")
    public List<OutboxMessage> outbox() {
        return outbox.findAll();
    }

    @GetMapping("/api/v1/published")
    public List<EventPublisher.PublishedEvent> published() {
        return publisher.published();
    }

    @PostMapping("/api/v1/broker/down")
    public Map<String, Object> setBrokerDown(@RequestParam boolean value) {
        publisher.setBrokerDown(value);
        return Map.of("brokerDown", publisher.isBrokerDown());
    }
}
