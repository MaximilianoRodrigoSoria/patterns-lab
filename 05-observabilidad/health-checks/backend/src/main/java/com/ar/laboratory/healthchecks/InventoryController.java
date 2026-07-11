package com.ar.laboratory.healthchecks;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Endpoint de negocio + un toggle para degradar la dependencia y ver el efecto en la readiness.
 *
 * <pre>
 *   GET  /inventory                          consulta el stock (negocio)
 *   POST /inventory/warehouse?reachable=false degrada el warehouse -> readiness DOWN
 *   GET  /actuator/health/liveness           ¿el proceso está vivo?
 *   GET  /actuator/health/readiness          ¿listo para tráfico? (incluye inventory)
 * </pre>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@RestController
public class InventoryController {

    private final InventoryHealthIndicator inventoryHealth;

    public InventoryController(InventoryHealthIndicator inventoryHealth) {
        this.inventoryHealth = inventoryHealth;
    }

    @GetMapping("/inventory")
    public Map<String, Object> inventory() {
        Map<String, Object> out = new LinkedHashMap<>();
        boolean ready = inventoryHealth.isWarehouseReachable();
        out.put("warehouseReachable", ready);
        out.put("stock", ready ? 42 : 0);
        return out;
    }

    @PostMapping("/inventory/warehouse")
    public Map<String, Object> toggleWarehouse(@RequestParam boolean reachable) {
        inventoryHealth.setWarehouseReachable(reachable);
        return Map.of("warehouseReachable", reachable,
                "note", reachable ? "readiness volverá a UP" : "readiness pasará a DOWN");
    }
}
