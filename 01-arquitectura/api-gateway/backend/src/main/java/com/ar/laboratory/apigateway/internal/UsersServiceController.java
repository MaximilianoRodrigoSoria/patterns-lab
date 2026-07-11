package com.ar.laboratory.apigateway.internal;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Servicio interno "users" (simulado). En producción sería un microservicio aparte, no
 * expuesto directamente al exterior: solo se llega vía el gateway.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@RestController
public class UsersServiceController {

    @GetMapping("/internal/users/{id}")
    public Map<String, Object> user(@PathVariable String id) {
        return Map.of("id", id, "name", "Usuario " + id, "service", "users");
    }
}
