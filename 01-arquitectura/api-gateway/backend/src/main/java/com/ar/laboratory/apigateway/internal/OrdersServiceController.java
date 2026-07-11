package com.ar.laboratory.apigateway.internal;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * Servicio interno "orders" (simulado).
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@RestController
public class OrdersServiceController {

    @GetMapping("/internal/orders")
    public Map<String, Object> orders(@RequestParam(defaultValue = "0") String userId) {
        return Map.of("userId", userId, "service", "orders",
                "orders", List.of(Map.of("id", "ORD-1", "total", 1500), Map.of("id", "ORD-2", "total", 890)));
    }
}
