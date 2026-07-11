package com.ar.laboratory.aoplogging;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/**
 * Demo auto-contenida del patron AOP aplicado a logging transversal (commonLogging).
 *
 * <p>Levanta una API REST minima; el aspecto {@code CommonLoggingAspect} registra
 * automaticamente REQUEST/RESPONSE/EXCEPTION de cada llamada sin que los controllers
 * ni los services contengan una sola linea de logging.</p>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@SpringBootApplication
@ConfigurationPropertiesScan
public class AopLoggingApplication {

    public static void main(String[] args) {
        SpringApplication.run(AopLoggingApplication.class, args);
    }
}
