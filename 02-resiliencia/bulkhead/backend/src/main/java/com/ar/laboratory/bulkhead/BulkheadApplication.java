package com.ar.laboratory.bulkhead;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Demo del patrón Bulkhead con Resilience4j.
 *
 * <p>Como los mamparos de un barco: divide el sistema en compartimentos para que una fuga no lo
 * hunda entero. Limita las llamadas concurrentes a un recurso; si se supera el cupo, las extra
 * se rechazan (fallback), evitando que una dependencia lenta consuma TODOS los hilos.</p>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@SpringBootApplication
public class BulkheadApplication {

    public static void main(String[] args) {
        SpringApplication.run(BulkheadApplication.class, args);
    }
}
