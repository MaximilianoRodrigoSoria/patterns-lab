package com.ar.laboratory.bulkhead;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * GET /work — protegido por el bulkhead (2 concurrentes). Disparalo en paralelo varias veces
 * para ver aparecer el BULKHEAD_FULL.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@RestController
public class WorkController {

    private final WorkService service;

    public WorkController(WorkService service) {
        this.service = service;
    }

    @GetMapping("/work")
    public Map<String, String> work() {
        return Map.of("result", service.work());
    }
}
