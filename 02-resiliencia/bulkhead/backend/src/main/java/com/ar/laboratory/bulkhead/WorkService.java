package com.ar.laboratory.bulkhead;

import io.github.resilience4j.bulkhead.annotation.Bulkhead;
import org.springframework.stereotype.Service;

/**
 * Trabajo protegido por un bulkhead: solo se permiten N llamadas concurrentes (2 en la demo).
 * Si ya hay N en curso, la nueva se rechaza al instante (fallback) en vez de encolarse y
 * consumir un hilo más.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Service
public class WorkService {

    @Bulkhead(name = "pool", fallbackMethod = "fallback")
    public String work() {
        sleep(400); // simula una operación que ocupa el compartimento un rato
        return "trabajo completado";
    }

    @SuppressWarnings("unused")
    private String fallback(Throwable t) {
        return "BULKHEAD_FULL: sin capacidad concurrente, probá más tarde";
    }

    private void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
