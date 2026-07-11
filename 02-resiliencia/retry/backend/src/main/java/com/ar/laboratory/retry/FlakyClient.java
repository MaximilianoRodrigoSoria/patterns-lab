package com.ar.laboratory.retry;

import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Dependencia con fallos transitorios: falla las primeras {@code failuresBeforeSuccess}
 * invocaciones y luego responde OK, para mostrar cómo el retry se recupera solo.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Component
public class FlakyClient {

    private final AtomicInteger attempts = new AtomicInteger(0);
    private volatile int failuresBeforeSuccess = 2;

    public String call() {
        int attempt = attempts.incrementAndGet();
        if (attempt <= failuresBeforeSuccess) {
            throw new IllegalStateException("fallo transitorio en el intento " + attempt);
        }
        return "OK en el intento " + attempt;
    }

    public void reset(int failuresBeforeSuccess) {
        this.failuresBeforeSuccess = failuresBeforeSuccess;
        this.attempts.set(0);
    }

    public int attempts() {
        return attempts.get();
    }
}
