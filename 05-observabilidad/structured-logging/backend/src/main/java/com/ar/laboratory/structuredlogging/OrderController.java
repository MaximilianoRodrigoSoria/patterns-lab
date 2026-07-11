package com.ar.laboratory.structuredlogging;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoint de negocio que dispara la operación logueada en JSON.
 *
 * <pre>
 *   GET /order?userId=U-42   loguea 3 líneas JSON con traceId + userId y devuelve el resultado
 * </pre>
 *
 * Mirá la salida del proceso: cada línea es un objeto JSON con timestamp, level, message,
 * traceId y userId.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@RestController
public class OrderController {

    private final OrderService service;

    public OrderController(OrderService service) {
        this.service = service;
    }

    @GetMapping("/order")
    public OrderService.OrderResult order(@RequestParam(defaultValue = "U-1") String userId) {
        return service.placeOrder(userId);
    }
}
