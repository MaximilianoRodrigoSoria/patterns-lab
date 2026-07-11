package com.ar.laboratory.aopretry.shared;

import org.springframework.stereotype.Component;

import java.time.LocalTime;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Traza en memoria de cada intento realizado por el {@link RetryAspect}, para poder
 * observar en {@code GET /retry-log} como se reintenta y cuando finalmente se resuelve.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Component
public class RetryLog {

    public record Entry(String time, String method, int attempt, int maxAttempts, String outcome) {
    }

    private final List<Entry> entries = new CopyOnWriteArrayList<>();

    public void add(String method, int attempt, int maxAttempts, String outcome) {
        entries.add(new Entry(LocalTime.now().toString(), method, attempt, maxAttempts, outcome));
    }

    public List<Entry> all() {
        return List.copyOf(entries);
    }
}
