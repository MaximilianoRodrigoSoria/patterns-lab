package com.ar.laboratory.bff.internal;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * Servicios internos simulados (users, orders, recommendations). En producción serían tres
 * microservicios distintos; el BFF los orquesta.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@RestController
public class InternalServices {

    @GetMapping("/internal/users/{id}")
    public Map<String, Object> user(@PathVariable String id) {
        return Map.of("id", id, "name", "Maxi " + id, "tier", "GOLD", "email", "maxi" + id + "@demo.com");
    }

    @GetMapping("/internal/orders")
    public List<Map<String, Object>> orders(@RequestParam String userId) {
        return List.of(
                Map.of("id", "ORD-1001", "total", 1500, "status", "DELIVERED"),
                Map.of("id", "ORD-1002", "total", 890, "status", "SHIPPED"));
    }

    @GetMapping("/internal/recommendations")
    public List<Map<String, Object>> recommendations(@RequestParam String userId) {
        return List.of(
                Map.of("sku", "KB-01", "name", "Teclado mecanico"),
                Map.of("sku", "MS-02", "name", "Mouse ergonomico"),
                Map.of("sku", "HP-03", "name", "Auriculares"));
    }
}
