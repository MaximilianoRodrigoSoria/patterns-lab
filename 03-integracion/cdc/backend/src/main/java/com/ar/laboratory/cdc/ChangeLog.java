package com.ar.laboratory.cdc;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Simula el <b>log de transacciones</b> de la base (redo log / binlog / WAL). Cada operación de
 * datos deja una entrada con un LSN (log sequence number) creciente. Un capturador CDC lee de
 * acá para producir eventos de cambio.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Component
public class ChangeLog {

    /** Una entrada del log: LSN, operación (INSERT/UPDATE/DELETE), tabla y after-image. */
    public record ChangeEvent(long lsn, String op, String table, String pk, String after) {
    }

    private final List<ChangeEvent> entries = new CopyOnWriteArrayList<>();
    private final AtomicLong lsn = new AtomicLong(0);

    public ChangeEvent append(String op, String table, String pk, String after) {
        ChangeEvent e = new ChangeEvent(lsn.getAndIncrement(), op, table, pk, after);
        entries.add(e);
        return e;
    }

    public List<ChangeEvent> since(long fromLsn) {
        return entries.stream().filter(e -> e.lsn() >= fromLsn).toList();
    }

    public List<ChangeEvent> all() {
        return List.copyOf(entries);
    }
}
