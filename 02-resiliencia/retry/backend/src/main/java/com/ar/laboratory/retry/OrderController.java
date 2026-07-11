package com.ar.laboratory.retry;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * API de la demo.
 *
 * <pre>
 *   POST /reset?failures=2   la dependencia fallará las próximas N veces y luego OK
 *   GET  /fetch              llama con retry; devuelve en qué intento tuvo éxito
 * </pre>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@RestController
public class OrderController {

    private final OrderService service;
    private final FlakyClient client;

    public OrderController(OrderService service, FlakyClient client) {
        this.service = service;
        this.client = client;
    }

    @PostMapping("/reset")
    public Map<String, Object> reset(@RequestParam(defaultValue = "2") int failures) {
        client.reset(failures);
        return Map.of("failuresBeforeSuccess", failures);
    }

    @GetMapping("/fetch")
    public Map<String, Object> fetch() {
        String result = service.fetch();
        return Map.of("result", result, "totalAttempts", client.attempts());
    }
}
