package com.ar.laboratory.optimisticlock;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Precarga cuentas de ejemplo para que los curl del README funcionen ni bien levanta.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private final AccountRepository accounts;

    public DataSeeder(AccountRepository accounts) {
        this.accounts = accounts;
    }

    @Override
    public void run(String... args) {
        accounts.save(new Account(1L, "Maxi", 150000));
        accounts.save(new Account(2L, "Ana", 90000));
    }
}
