package com.ar.laboratory.idempotencia;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Demo del patrón Idempotencia (Idempotency-Key).
 *
 * <p>Permite reintentar una operación mutante sin duplicar efectos: el cliente manda una
 * clave única por intención (header {@code Idempotency-Key}); si el servidor ya la vio,
 * devuelve el <b>mismo</b> resultado en vez de ejecutar de nuevo. Clave para pagos y para que
 * los reintentos sean seguros.</p>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@SpringBootApplication
public class IdempotenciaApplication {

    public static void main(String[] args) {
        SpringApplication.run(IdempotenciaApplication.class, args);
    }
}
