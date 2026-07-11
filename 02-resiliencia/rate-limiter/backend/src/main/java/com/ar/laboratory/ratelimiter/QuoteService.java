package com.ar.laboratory.ratelimiter;

import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import org.springframework.stereotype.Service;

/**
 * Servicio protegido por un rate limiter: si se superan N llamadas por ventana, Resilience4j
 * lanza {@code RequestNotPermitted} y se cae al fallback (respuesta 429-like).
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Service
public class QuoteService {

    @RateLimiter(name = "quotes", fallbackMethod = "fallback")
    public String quote() {
        return "cotización: USD 1.234,56";
    }

    @SuppressWarnings("unused")
    private String fallback(Throwable t) {
        return "RATE_LIMITED: demasiadas solicitudes, probá de nuevo en un momento";
    }
}
