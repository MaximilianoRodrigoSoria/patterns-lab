package com.ar.laboratory.cdc;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Demo de Change Data Capture (CDC).
 *
 * <p>En vez de que la app publique eventos "a mano", CDC deriva un flujo de cambios leyendo el
 * <b>log de transacciones</b> de la base: cada INSERT/UPDATE/DELETE se convierte en un evento de
 * cambio. La demo simula el redo/binlog con una tabla en memoria y un "capturador".</p>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@SpringBootApplication
public class CdcApplication {

    public static void main(String[] args) {
        SpringApplication.run(CdcApplication.class, args);
    }
}
