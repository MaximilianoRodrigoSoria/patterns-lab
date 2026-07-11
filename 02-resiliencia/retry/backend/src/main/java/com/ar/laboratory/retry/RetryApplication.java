package com.ar.laboratory.retry;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Demo del patrón Retry con Resilience4j.
 *
 * <p>Ante un fallo <b>transitorio</b> (un blip de red, un lock momentáneo), reintentar unas
 * pocas veces con una espera entre intentos suele resolver el problema sin molestar al usuario.
 * La clave: reintentar solo lo que es transitorio e idempotente, con un tope de intentos.</p>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@SpringBootApplication
public class RetryApplication {

    public static void main(String[] args) {
        SpringApplication.run(RetryApplication.class, args);
    }
}
