package com.ar.laboratory.eventsourcing.store;

import com.ar.laboratory.eventsourcing.events.AccountEvent;
import com.ar.laboratory.eventsourcing.events.StoredEvent;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Event store append-only (en memoria para la demo). Solo permite <b>agregar</b> eventos;
 * nunca actualizar ni borrar: el log de eventos es inmutable y es la fuente de verdad.
 *
 * <p>En un sistema real sería una base especializada (EventStoreDB) o una tabla con
 * (aggregate_id, sequence, payload) y una restricción de unicidad para el control de
 * concurrencia optimista.</p>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Repository
public class EventStore {

    private final Map<String, List<StoredEvent>> streams = new ConcurrentHashMap<>();

    /** Agrega un evento al stream del aggregate y devuelve cómo quedó persistido. */
    public synchronized StoredEvent append(AccountEvent event) {
        List<StoredEvent> stream = streams.computeIfAbsent(event.accountId(), k -> new CopyOnWriteArrayList<>());
        StoredEvent stored = StoredEvent.of(stream.size() + 1, event);
        stream.add(stored);
        return stored;
    }

    /** Todos los eventos del aggregate, en orden. */
    public List<StoredEvent> load(String accountId) {
        return List.copyOf(streams.getOrDefault(accountId, List.of()));
    }

    /** Eventos hasta una secuencia dada (inclusive), para "viajar en el tiempo". */
    public List<StoredEvent> loadUpTo(String accountId, long sequence) {
        return streams.getOrDefault(accountId, List.of()).stream()
                .filter(e -> e.sequence() <= sequence)
                .toList();
    }

    public boolean exists(String accountId) {
        return streams.containsKey(accountId);
    }
}
