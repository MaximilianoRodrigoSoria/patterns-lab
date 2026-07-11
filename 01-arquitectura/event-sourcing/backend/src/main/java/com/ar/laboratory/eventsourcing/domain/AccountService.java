package com.ar.laboratory.eventsourcing.domain;

import com.ar.laboratory.eventsourcing.events.AccountEvent;
import com.ar.laboratory.eventsourcing.events.StoredEvent;
import com.ar.laboratory.eventsourcing.store.EventStore;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

/**
 * Casos de uso de la cuenta. Cada comando: (1) reconstruye el estado desde los eventos,
 * (2) valida la regla de negocio contra ese estado, y (3) si es válida, <b>agrega un nuevo
 * evento</b> al store. Nunca se modifica un evento existente.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Service
public class AccountService {

    private final EventStore eventStore;

    public AccountService(EventStore eventStore) {
        this.eventStore = eventStore;
    }

    public String open(String owner) {
        String id = "ACC-" + UUID.randomUUID().toString().substring(0, 8);
        eventStore.append(new AccountEvent.AccountOpened(id, owner));
        return id;
    }

    public void deposit(String id, long amountCents) {
        requirePositive(amountCents);
        load(id); // valida que exista
        eventStore.append(new AccountEvent.MoneyDeposited(id, amountCents));
    }

    public void withdraw(String id, long amountCents) {
        requirePositive(amountCents);
        Account account = load(id);
        if (account.getBalanceCents() < amountCents) {
            throw new IllegalArgumentException("Saldo insuficiente");
        }
        eventStore.append(new AccountEvent.MoneyWithdrawn(id, amountCents));
    }

    public AccountView state(String id) {
        return AccountView.from(load(id));
    }

    /** "Viaje en el tiempo": estado tal como estaba hasta la secuencia indicada. */
    public AccountView stateAt(String id, long sequence) {
        List<StoredEvent> events = eventStore.loadUpTo(id, sequence);
        if (events.isEmpty()) {
            throw new IllegalArgumentException("Cuenta o versión no encontrada: " + id + "@" + sequence);
        }
        return AccountView.from(Account.rebuild(events));
    }

    public List<StoredEvent> history(String id) {
        List<StoredEvent> events = eventStore.load(id);
        if (events.isEmpty()) {
            throw new IllegalArgumentException("Cuenta no encontrada: " + id);
        }
        return events;
    }

    private Account load(String id) {
        List<StoredEvent> events = eventStore.load(id);
        if (events.isEmpty()) {
            throw new IllegalArgumentException("Cuenta no encontrada: " + id);
        }
        return Account.rebuild(events);
    }

    private void requirePositive(long amountCents) {
        if (amountCents <= 0) {
            throw new IllegalArgumentException("El monto debe ser positivo");
        }
    }
}
