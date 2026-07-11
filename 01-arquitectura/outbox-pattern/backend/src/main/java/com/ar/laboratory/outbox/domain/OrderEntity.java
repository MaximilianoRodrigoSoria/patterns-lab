package com.ar.laboratory.outbox.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

/**
 * Estado de negocio: el pedido. Se guarda en la MISMA transacción que su mensaje de outbox,
 * garantizando que "pedido creado" y "evento a publicar" se confirman juntos o ninguno.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Entity
@Table(name = "orders")
public class OrderEntity {

    @Id
    private String id;
    private String customer;
    private long amountCents;
    private String status;
    private Instant createdAt;

    protected OrderEntity() {
    }

    public OrderEntity(String id, String customer, long amountCents) {
        this.id = id;
        this.customer = customer;
        this.amountCents = amountCents;
        this.status = "CREATED";
        this.createdAt = Instant.now();
    }

    public String getId() {
        return id;
    }

    public String getCustomer() {
        return customer;
    }

    public long getAmountCents() {
        return amountCents;
    }

    public String getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
