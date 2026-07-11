package com.ar.laboratory.resilience4j;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Módulo introductorio de Resilience4j: muestra cómo se <b>combinan</b> los patrones sobre una
 * misma llamada — Retry (para transitorios) + Circuit Breaker (para fallos sostenidos) +
 * Fallback (degradación). Es el "índice" de los otros módulos de la categoría.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@SpringBootApplication
public class Resilience4jApplication {

    public static void main(String[] args) {
        SpringApplication.run(Resilience4jApplication.class, args);
    }
}
