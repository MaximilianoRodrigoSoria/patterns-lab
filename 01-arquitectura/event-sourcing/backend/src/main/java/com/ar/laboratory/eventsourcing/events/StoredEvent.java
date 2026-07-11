package com.ar.laboratory.eventsourcing.events;

import java.time.Instant;

/**
 * Un evento tal como queda persistido en el event store: su número de secuencia (versión
 * del aggregate), el instante en que ocurrió, el tipo y el propio evento de dominio.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
public record StoredEvent(long sequence, Instant occurredAt, String type, AccountEvent event) {

    public static StoredEvent of(long sequence, AccountEvent event) {
        return new StoredEvent(sequence, Instant.now(), event.getClass().getSimpleName(), event);
    }
}
