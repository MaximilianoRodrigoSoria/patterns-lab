package com.ar.laboratory.cqrs;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Demo del patrón CQRS (Command Query Responsibility Segregation).
 *
 * <p>Separa el modelo de ESCRITURA (comandos, normalizado, con reglas de negocio) del de
 * LECTURA (consultas, denormalizado, listo para pantalla). Un proyector escucha los eventos
 * de dominio y mantiene el read model actualizado.</p>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@SpringBootApplication
public class CqrsApplication {

    public static void main(String[] args) {
        SpringApplication.run(CqrsApplication.class, args);
    }
}
