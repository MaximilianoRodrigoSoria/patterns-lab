package com.ar.laboratory.metrics;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Endpoint de negocio cuya actividad alimenta las métricas.
 *
 * <pre>
 *   GET /checkout               procesa un checkout (counter++, timer, gauge)
 *   GET /actuator/prometheus    todas las métricas en formato Prometheus
 * </pre>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@RestController
public class CheckoutController {

    private final CheckoutService service;

    public CheckoutController(CheckoutService service) {
        this.service = service;
    }

    @GetMapping("/checkout")
    public Map<String, Object> checkout() {
        return service.checkout();
    }
}
