package com.ar.laboratory.retry;

import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.stereotype.Service;

/**
 * Reintenta la llamada al cliente inestable. Con {@code @Retry}, Resilience4j vuelve a invocar
 * el método hasta {@code max-attempts} veces con una espera entre intentos; si igual falla,
 * cae al {@code fallback}.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Service
public class OrderService {

    private final FlakyClient client;

    public OrderService(FlakyClient client) {
        this.client = client;
    }

    @Retry(name = "orders", fallbackMethod = "fallback")
    public String fetch() {
        return client.call();
    }

    @SuppressWarnings("unused")
    private String fallback(Throwable t) {
        return "FALLBACK: no se pudo tras varios reintentos - " + t.getMessage();
    }
}
