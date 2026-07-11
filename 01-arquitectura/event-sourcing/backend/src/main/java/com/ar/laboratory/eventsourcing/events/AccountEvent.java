package com.ar.laboratory.eventsourcing.events;

/**
 * Eventos de dominio de una cuenta. En event sourcing, <b>los eventos son la fuente de
 * verdad</b>: no se guarda el estado actual, sino la secuencia de hechos que lo produjeron.
 * El estado (saldo) se deriva reproduciendo (replay) estos eventos.
 *
 * <p>{@code sealed} + {@code record} permiten un switch exhaustivo con pattern matching.</p>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
public sealed interface AccountEvent
        permits AccountEvent.AccountOpened, AccountEvent.MoneyDeposited, AccountEvent.MoneyWithdrawn {

    String accountId();

    record AccountOpened(String accountId, String owner) implements AccountEvent {
    }

    record MoneyDeposited(String accountId, long amountCents) implements AccountEvent {
    }

    record MoneyWithdrawn(String accountId, long amountCents) implements AccountEvent {
    }
}
