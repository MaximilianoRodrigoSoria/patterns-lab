package com.ar.laboratory.optimisticlock;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Version;
import jakarta.persistence.Table;

/**
 * Cuenta bancaria con control de concurrencia optimista.
 *
 * <p>El campo anotado con {@link Version} es la clave del patrón: Hibernate lo incrementa en
 * cada UPDATE y lo usa en el WHERE. Nunca se setea a mano; lo gestiona el proveedor JPA.</p>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Entity
@Table(name = "accounts")
public class Account {

    @Id
    private Long id;

    private String owner;

    private long balanceCents;

    /** Columna de versión: se compara y se incrementa en cada UPDATE (optimistic locking). */
    @Version
    private long version;

    protected Account() {
    }

    public Account(Long id, String owner, long balanceCents) {
        this.id = id;
        this.owner = owner;
        this.balanceCents = balanceCents;
    }

    public Long getId() {
        return id;
    }

    public String getOwner() {
        return owner;
    }

    public long getBalanceCents() {
        return balanceCents;
    }

    public void setBalanceCents(long balanceCents) {
        this.balanceCents = balanceCents;
    }

    public long getVersion() {
        return version;
    }
}
