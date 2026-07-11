package com.ar.laboratory.clean;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Demo de Clean Architecture.
 *
 * <p>Capas concéntricas: Entities → Use Cases → Interface Adapters → Frameworks & Drivers.
 * La <b>regla de dependencia</b> exige que el código fuente apunte solo hacia adentro; los
 * boundaries (interfaces) permiten que el flujo cruce las capas sin invertir esa dirección.</p>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@SpringBootApplication
public class CleanApplication {

    public static void main(String[] args) {
        SpringApplication.run(CleanApplication.class, args);
    }
}
