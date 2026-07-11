package com.ar.laboratory.hexagonal;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Demo de Arquitectura Hexagonal (Ports & Adapters).
 *
 * <p>El dominio y la aplicación (el "hexágono") no dependen de ningún framework. Los
 * adaptadores de entrada (web) y de salida (persistencia) dependen del núcleo a través de
 * puertos (interfaces). La dependencia siempre apunta hacia adentro.</p>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@SpringBootApplication
public class HexagonalApplication {

    public static void main(String[] args) {
        SpringApplication.run(HexagonalApplication.class, args);
    }
}
