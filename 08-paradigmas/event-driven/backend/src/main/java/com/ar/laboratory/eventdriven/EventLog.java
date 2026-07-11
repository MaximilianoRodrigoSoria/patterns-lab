package com.ar.laboratory.eventdriven;

import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Registro en memoria de lo que <b>reaccionó</b> a cada evento. Lo usan los listeners para dejar
 * traza y el endpoint {@code GET /events-log} para mostrar el efecto del desacoplamiento.
 * Es thread-safe porque con {@code @Async} varios listeners escriben en paralelo.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Component
public class EventLog {

    /** Una entrada del log: qué consumidor reaccionó a qué pedido y en qué hilo. */
    public record Entry(String listener, String orderId, String detail, String thread, String at) {}

    private final List<Entry> entries = new CopyOnWriteArrayList<>();

    public void record(String listener, String orderId, String detail) {
        entries.add(new Entry(listener, orderId, detail, Thread.currentThread().getName(), Instant.now().toString()));
    }

    public List<Entry> all() {
        return List.copyOf(entries);
    }
}
