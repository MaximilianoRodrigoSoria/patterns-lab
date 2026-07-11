package com.ar.laboratory.eventsourcing;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Demo del patrón Event Sourcing.
 *
 * <p>El estado no se almacena: se guardan los <b>eventos</b> (fuente de verdad) y el estado
 * actual se reconstruye reproduciéndolos (replay). Permite auditoría total e incluso
 * "viajar en el tiempo" al estado en cualquier versión.</p>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@SpringBootApplication
public class EventSourcingApplication {

    public static void main(String[] args) {
        SpringApplication.run(EventSourcingApplication.class, args);
    }
}
