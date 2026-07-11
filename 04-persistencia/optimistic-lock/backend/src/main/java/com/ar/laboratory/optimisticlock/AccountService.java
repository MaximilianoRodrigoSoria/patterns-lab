package com.ar.laboratory.optimisticlock;

import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Lógica de negocio de las cuentas. La actualización aplica bloqueo optimista en dos capas:
 *
 * <ol>
 *   <li><b>Precondición explícita:</b> compara la versión que envía el cliente con la de la
 *       base; si difiere, falla rápido con {@link StaleVersionException} (lost update evitado).</li>
 *   <li><b>Garantía del proveedor JPA:</b> al guardar, Hibernate agrega {@code WHERE version = ?}.
 *       Si dos escrituras compiten, la segunda afecta 0 filas y lanza
 *       {@link ObjectOptimisticLockingFailureException}.</li>
 * </ol>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Service
public class AccountService {

    private final AccountRepository accounts;

    public AccountService(AccountRepository accounts) {
        this.accounts = accounts;
    }

    @Transactional(readOnly = true)
    public Account get(Long id) {
        return accounts.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Cuenta inexistente: " + id));
    }

    /**
     * Actualiza el saldo exigiendo que la versión enviada coincida con la persistida.
     *
     * @param id              cuenta a actualizar
     * @param newBalanceCents nuevo saldo
     * @param expectedVersion versión que el cliente leyó (viaja en el body del PUT)
     * @throws StaleVersionException si la versión ya avanzó (otro update ganó la carrera)
     */
    @Transactional
    public Account updateBalance(Long id, long newBalanceCents, long expectedVersion) {
        Account account = accounts.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Cuenta inexistente: " + id));

        if (account.getVersion() != expectedVersion) {
            throw new StaleVersionException(
                    "Conflicto de versión en la cuenta " + id + ": esperabas v" + expectedVersion
                            + " pero la actual es v" + account.getVersion()
                            + ". Volvé a leer y reintentá.");
        }

        account.setBalanceCents(newBalanceCents);
        // Hibernate ejecuta UPDATE ... SET version = version + 1 WHERE id = ? AND version = ?
        return accounts.save(account);
    }
}
