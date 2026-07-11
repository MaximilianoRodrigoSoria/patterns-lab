package com.ar.laboratory.outbox;

import com.ar.laboratory.outbox.app.OrderService;
import com.ar.laboratory.outbox.outbox.EventPublisher;
import com.ar.laboratory.outbox.repo.OutboxRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

/**
 * Verifica el patrón: crear un pedido persiste el evento en el outbox (misma tx) y el relay
 * lo publica; si el broker está caído el mensaje queda pendiente y se reintenta al recuperarse.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@SpringBootTest(properties = "outbox.relay.delay-ms=300")
class OutboxFlowTest {

    @Autowired
    private OrderService orderService;

    @Autowired
    private OutboxRepository outbox;

    @Autowired
    private EventPublisher publisher;

    @Test
    void crearPedidoPersisteElEventoYElRelayLoPublica() {
        long before = outbox.count();

        String id = orderService.createOrder("Maxi", 150000);

        // El evento quedó en el outbox junto con el pedido (misma transacción).
        assertThat(outbox.count()).isEqualTo(before + 1);

        // El relay termina publicándolo al broker.
        await().atMost(Duration.ofSeconds(5)).untilAsserted(() ->
                assertThat(publisher.published())
                        .anyMatch(e -> e.aggregateId().equals(id) && e.eventType().equals("OrderCreated")));
    }

    @Test
    void siElBrokerFallaElMensajeSeReintentaAlRecuperarse() {
        publisher.setBrokerDown(true);
        String id = orderService.createOrder("Ana", 90000);

        // Con el broker caído, no se publica y el mensaje sigue pendiente.
        await().during(Duration.ofSeconds(1)).atMost(Duration.ofSeconds(2)).untilAsserted(() ->
                assertThat(publisher.published()).noneMatch(e -> e.aggregateId().equals(id)));

        // Al recuperarse el broker, el relay lo reintenta y publica (at-least-once).
        publisher.setBrokerDown(false);
        await().atMost(Duration.ofSeconds(5)).untilAsserted(() ->
                assertThat(publisher.published()).anyMatch(e -> e.aggregateId().equals(id)));
    }
}
