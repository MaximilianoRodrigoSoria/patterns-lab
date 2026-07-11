package com.ar.laboratory.pessimisticlock;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Butaca de un evento. Solo una reserva puede ganarla; el bloqueo pesimista serializa el acceso.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Entity
@Table(name = "seats")
public class Seat {

    @Id
    private String id;

    private String section;

    private boolean reserved;

    private String reservedBy;

    protected Seat() {
    }

    public Seat(String id, String section) {
        this.id = id;
        this.section = section;
        this.reserved = false;
    }

    public String getId() {
        return id;
    }

    public String getSection() {
        return section;
    }

    public boolean isReserved() {
        return reserved;
    }

    public String getReservedBy() {
        return reservedBy;
    }

    public void reserveFor(String customer) {
        this.reserved = true;
        this.reservedBy = customer;
    }
}
