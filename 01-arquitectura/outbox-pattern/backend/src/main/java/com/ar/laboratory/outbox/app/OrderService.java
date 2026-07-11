package com.ar.laboratory.outbox.app;

import com.ar.laboratory.outbox.domain.OrderEntity;
import com.ar.laboratory.outbox.outbox.OutboxMessage;
import com.ar.laboratory.outbox.repo.OrderRepository;
import com.ar.laboratory.outbox.repo.OutboxRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.UUID;

/**
 * Crea el pedido y, en la MISMA transacción, inserta el evento en la tabla outbox.
 *
 * <p>Ese es el corazón del patrón: como ambos writes son parte de una única transacción de
 * base de datos, o se confirman los dos o ninguno. Se elimina el problema del <b>dual-write</b>
 * (guardar en la base y publicar en el broker por separado, con riesgo de que uno falle).</p>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Service
public class OrderService {

    private final OrderRepository orders;
    private final OutboxRepository outbox;
    private final ObjectMapper objectMapper;

    public OrderService(OrderRepository orders, OutboxRepository outbox, ObjectMapper objectMapper) {
        this.orders = orders;
        this.outbox = outbox;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public String createOrder(String customer, long amountCents) {
        String id = "ORD-" + UUID.randomUUID().toString().substring(0, 8);
        OrderEntity order = new OrderEntity(id, customer, amountCents);
        orders.save(order);

        // MISMO @Transactional: el evento se persiste junto con el pedido.
        String payload = toJson(Map.of("orderId", id, "customer", customer, "amountCents", amountCents));
        outbox.save(new OutboxMessage("Order", id, "OrderCreated", payload));

        return id;
    }

    private String toJson(Map<String, Object> data) {
        try {
            return objectMapper.writeValueAsString(data);
        } catch (Exception e) {
            return "{}";
        }
    }
}
