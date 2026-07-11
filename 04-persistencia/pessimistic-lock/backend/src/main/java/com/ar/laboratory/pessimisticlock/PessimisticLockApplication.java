package com.ar.laboratory.pessimisticlock;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Demo de Bloqueo Pesimista con JPA @Lock(PESSIMISTIC_WRITE).
 *
 * <p>Al reservar una butaca, el repositorio hace {@code SELECT ... FOR UPDATE}: la fila queda
 * bloqueada en la base hasta el commit. Cualquier otra transacción que intente reservar la misma
 * butaca espera su turno, garantizando que no se venda dos veces (a diferencia del optimista,
 * que deja competir y detecta el choque al final).</p>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@SpringBootApplication
public class PessimisticLockApplication {

    public static void main(String[] args) {
        SpringApplication.run(PessimisticLockApplication.class, args);
    }
}
