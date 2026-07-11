package com.ar.laboratory.timelimiter;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Demo del patrón Time Limiter con Resilience4j.
 *
 * <p>Pone un límite de tiempo a una operación potencialmente lenta: si no responde dentro del
 * timeout, se cancela y se cae a un fallback, en vez de dejar al llamador colgado.</p>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@SpringBootApplication
public class TimeLimiterApplication {

    public static void main(String[] args) {
        SpringApplication.run(TimeLimiterApplication.class, args);
    }
}
