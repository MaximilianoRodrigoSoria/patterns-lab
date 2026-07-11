package com.ar.laboratory.eventsourcing.domain;

import com.ar.laboratory.eventsourcing.events.AccountEvent;
import com.ar.laboratory.eventsourcing.events.StoredEvent;

import java.util.List;

/**
 * Aggregate Cuenta. Su estado (owner, saldo, versión) NO se guarda: se <b>reconstruye</b>
 * reproduciendo los eventos con {@link #apply(AccountEvent)}. Eso es event sourcing: el
 * estado es una proyección del log de eventos.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
public class Account {

    private String id;
    private String owner;
    private long balanceCents;
    private long version;

    /** Reproduce (replay) la lista de eventos para reconstruir el estado actual. */
    public static Account rebuild(List<StoredEvent> events) {
        Account account = new Account();
        for (StoredEvent stored : events) {
            account.apply(stored.event());
            account.version = stored.sequence();
        }
        return account;
    }

    /** Aplica un evento al estado. Es la única forma de mutar el aggregate. */
    public void apply(AccountEvent event) {
        switch (event) {
            case AccountEvent.AccountOpened e -> {
                this.id = e.accountId();
                this.owner = e.owner();
                this.balanceCents = 0;
            }
            case AccountEvent.MoneyDeposited e -> this.balanceCents += e.amountCents();
            case AccountEvent.MoneyWithdrawn e -> this.balanceCents -= e.amountCents();
        }
    }

    public boolean isNew() {
        return id == null;
    }

    public String getId() {
        return id;
    }

    public String getOwner() {
        return owner;
    }

    public long getBalanceCents() {
        return balanceCents;
    }

    public long getVersion() {
        return version;
    }
}
