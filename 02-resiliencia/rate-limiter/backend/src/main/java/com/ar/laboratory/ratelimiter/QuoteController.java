package com.ar.laboratory.ratelimiter;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * GET /quote — protegido por el rate limiter (3 req/seg en la demo). Llamalo rápido varias
 * veces para ver aparecer el RATE_LIMITED.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@RestController
public class QuoteController {

    private final QuoteService service;

    public QuoteController(QuoteService service) {
        this.service = service;
    }

    @GetMapping("/quote")
    public Map<String, String> quote() {
        return Map.of("result", service.quote());
    }
}
