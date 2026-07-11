package com.ar.laboratory.ratelimiter;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Demo del patrón Rate Limiter con Resilience4j.
 *
 * <p>Limita cuántas llamadas se permiten por ventana de tiempo. Protege un recurso de la
 * sobrecarga y garantiza un reparto justo: al superar el límite, la llamada se rechaza (o
 * espera) en vez de tumbar el servicio.</p>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@SpringBootApplication
public class RateLimiterApplication {

    public static void main(String[] args) {
        SpringApplication.run(RateLimiterApplication.class, args);
    }
}
