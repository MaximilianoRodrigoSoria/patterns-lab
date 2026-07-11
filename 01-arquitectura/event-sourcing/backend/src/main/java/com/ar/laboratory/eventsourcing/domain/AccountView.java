package com.ar.laboratory.eventsourcing.domain;

/**
 * Vista del estado actual (o histórico) de una cuenta, reconstruido desde los eventos.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
public record AccountView(String id, String owner, long balanceCents, String balanceLabel, long version) {

    public static AccountView from(Account account) {
        String label = String.format(java.util.Locale.US, "$%,.2f", account.getBalanceCents() / 100.0);
        return new AccountView(account.getId(), account.getOwner(), account.getBalanceCents(), label, account.getVersion());
    }
}
