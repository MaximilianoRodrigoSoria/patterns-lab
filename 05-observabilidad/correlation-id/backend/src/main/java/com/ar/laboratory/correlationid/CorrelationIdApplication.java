package com.ar.laboratory.correlationid;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Demo del patrón correlation-id: un identificador único por request, propagado con MDC a
 * cada línea de log y reenviado a los servicios downstream.
 *
 * <p>Complementa al módulo <b>aop-logging</b>: el commonLogging decide qué se loguea; el
 * correlation-id garantiza que todas esas trazas de una misma request compartan un id.</p>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@SpringBootApplication
public class CorrelationIdApplication {

    public static void main(String[] args) {
        SpringApplication.run(CorrelationIdApplication.class, args);
    }
}
