package com.ar.laboratory.softdelete;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Demo de Borrado Lógico (soft delete) con Hibernate @SQLDelete + @SQLRestriction.
 *
 * <p>Un DELETE no borra la fila: la marca {@code deleted = true}. Las consultas normales la
 * ocultan (gracias a @SQLRestriction), pero el registro sigue vivo en la tabla y puede recuperarse
 * o auditarse. Se demuestra con un endpoint que lista TODO por SQL nativo.</p>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@SpringBootApplication
public class SoftDeleteApplication {

    public static void main(String[] args) {
        SpringApplication.run(SoftDeleteApplication.class, args);
    }
}
