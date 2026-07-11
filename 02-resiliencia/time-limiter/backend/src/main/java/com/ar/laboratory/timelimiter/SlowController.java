package com.ar.laboratory.timelimiter;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * GET /slow?ms=1500 — si supera el timeout (1s) devuelve TIMEOUT; si no, OK.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@RestController
public class SlowController {

    private final SlowService service;

    public SlowController(SlowService service) {
        this.service = service;
    }

    @GetMapping("/slow")
    public CompletableFuture<Map<String, String>> slow(@RequestParam(defaultValue = "500") long ms) {
        return service.call(ms).thenApply(result -> Map.of("result", result));
    }
}
