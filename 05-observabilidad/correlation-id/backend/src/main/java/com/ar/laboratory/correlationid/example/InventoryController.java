package com.ar.laboratory.correlationid.example;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Servicio "downstream" simulado. Representa un segundo microservicio.
 *
 * <p>Cuando el {@code OrderController} lo llama con el RestClient, este endpoint recibe el
 * mismo {@code X-Correlation-Id}; el filtro lo repone en el MDC y por eso este log sale con
 * el MISMO id que el del pedido original.</p>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@RestController
public class InventoryController {

    private static final Logger log = LoggerFactory.getLogger(InventoryController.class);

    @GetMapping("/internal/inventory")
    public Map<String, Object> checkStock() {
        log.info("Consultando stock en el servicio de inventario");
        return Map.of("sku", "ABC-123", "available", 7);
    }
}
