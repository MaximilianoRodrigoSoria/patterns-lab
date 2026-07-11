package com.ar.laboratory.eventdriven;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationEventPublisher;

import java.util.concurrent.TimeUnit;

import static org.awaitility.Awaitility.await;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifica que al publicar un {@link OrderPlacedEvent} reaccionan los tres consumidores desacoplados
 * (facturación, stock y la notificación asíncrona), dejando traza en el {@link EventLog}.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@SpringBootTest
class OrderEventTest {

    @Autowired
    ApplicationEventPublisher publisher;
    @Autowired
    EventLog log;

    @Test
    void publicarEventoDisparaTresListeners() {
        publisher.publishEvent(new OrderPlacedEvent("ORD-TEST", "Maxi", 15000));

        // La notificación es @Async: esperamos hasta que las 3 reacciones estén registradas.
        await().atMost(3, TimeUnit.SECONDS).untilAsserted(() -> {
            long forOrder = log.all().stream().filter(e -> e.orderId().equals("ORD-TEST")).count();
            assertThat(forOrder).isEqualTo(3);
        });

        assertThat(log.all()).anyMatch(e -> e.listener().equals("facturacion"));
        assertThat(log.all()).anyMatch(e -> e.listener().equals("stock"));
        assertThat(log.all()).anyMatch(e -> e.listener().equals("notificacion"));
    }
}
