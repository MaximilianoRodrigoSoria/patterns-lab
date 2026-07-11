package com.ar.laboratory.timelimiter;

import io.github.resilience4j.timelimiter.annotation.TimeLimiter;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

/**
 * Operación potencialmente lenta protegida por un Time Limiter. Si tarda más que el timeout
 * (1s en la demo), Resilience4j la cancela y devuelve el fallback.
 *
 * <p>El Time Limiter opera sobre métodos que devuelven {@link CompletableFuture}.</p>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Service
public class SlowService {

    @TimeLimiter(name = "slow", fallbackMethod = "fallback")
    public CompletableFuture<String> call(long ms) {
        return CompletableFuture.supplyAsync(() -> {
            sleep(ms);
            return "OK en " + ms + "ms";
        });
    }

    @SuppressWarnings("unused")
    private CompletableFuture<String> fallback(long ms, Throwable t) {
        return CompletableFuture.completedFuture(
                "TIMEOUT: la operación (" + ms + "ms) excedió el límite - " + t.getClass().getSimpleName());
    }

    private void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
