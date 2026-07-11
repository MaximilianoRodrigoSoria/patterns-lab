package com.ar.laboratory.optimisticlock;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.orm.ObjectOptimisticLockingFailureException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Verifica el patrón: un update con la versión correcta la incrementa; con versión obsoleta
 * falla (StaleVersionException), y dos escrituras concurrentes sobre la misma versión disparan
 * la ObjectOptimisticLockingFailureException de Hibernate (evita el lost update).
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@SpringBootTest
class OptimisticLockTest {

    @Autowired
    private AccountService service;

    @Autowired
    private AccountRepository accounts;

    @Test
    void updateConVersionCorrectaIncrementaLaVersion() {
        accounts.save(new Account(10L, "Test", 1000));

        Account updated = service.updateBalance(10L, 2000, 0);

        assertThat(updated.getBalanceCents()).isEqualTo(2000);
        assertThat(updated.getVersion()).isEqualTo(1);
    }

    @Test
    void updateConVersionObsoletaEsRechazado() {
        accounts.save(new Account(11L, "Test", 1000));
        service.updateBalance(11L, 2000, 0); // ahora la versión es 1

        // el cliente todavía cree que va en v0 -> conflicto
        assertThatThrownBy(() -> service.updateBalance(11L, 3000, 0))
                .isInstanceOf(StaleVersionException.class);
    }

    @Test
    void dosEscriturasConcurrentesSobreLaMismaVersionFallan() {
        accounts.save(new Account(12L, "Test", 1000));

        // dos lecturas en transacciones distintas -> dos copias desprendidas con la misma versión
        Account copiaA = accounts.findById(12L).orElseThrow();
        Account copiaB = accounts.findById(12L).orElseThrow();
        assertThat(copiaA.getVersion()).isEqualTo(copiaB.getVersion());

        // el primero gana: la versión en la base pasa a 1
        copiaA.setBalanceCents(5000);
        accounts.saveAndFlush(copiaA);

        // el segundo trae versión obsoleta -> Hibernate lo detecta con WHERE version = ?
        copiaB.setBalanceCents(7000);
        assertThatThrownBy(() -> accounts.saveAndFlush(copiaB))
                .isInstanceOf(ObjectOptimisticLockingFailureException.class);
    }
}
