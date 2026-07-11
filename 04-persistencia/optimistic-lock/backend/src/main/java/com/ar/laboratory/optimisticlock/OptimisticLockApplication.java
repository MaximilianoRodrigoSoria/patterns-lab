package com.ar.laboratory.optimisticlock;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Demo de Bloqueo Optimista con JPA @Version.
 *
 * <p>Resuelve el <b>lost update</b>: dos transacciones leen la misma fila y la actualizan sin
 * enterarse una de la otra, perdiéndose el primer cambio. Con una columna @Version, Hibernate
 * agrega {@code WHERE version = ?} al UPDATE; si la versión cambió, la actualización afecta 0
 * filas y se lanza ObjectOptimisticLockingFailureException (traducida a 409 Conflict).</p>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@SpringBootApplication
public class OptimisticLockApplication {

    public static void main(String[] args) {
        SpringApplication.run(OptimisticLockApplication.class, args);
    }
}
