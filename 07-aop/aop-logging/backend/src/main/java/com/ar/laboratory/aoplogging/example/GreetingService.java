package com.ar.laboratory.aoplogging.example;

import com.ar.laboratory.aoplogging.shared.logging.CommonsLogging;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * Logica de negocio del saludo. Notese que NO tiene ninguna linea de logging:
 * el commonLogging registra su entrada, salida y errores desde el aspecto.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Service
public class GreetingService {

    @CommonsLogging(tag = "GREETING", type = "QUERY", path = "greeting.service")
    public GreetingResponse greet(String name) {
        if (name == null || name.isBlank()) {
            // Este fallo lo captura el aspecto y lo emite como evento EXCEPTION.
            throw new IllegalArgumentException("El nombre no puede estar vacio");
        }
        String message = "Hola, %s! Bienvenido al laboratorio de AOP.".formatted(name.trim());
        return new GreetingResponse(message, LocalDateTime.now());
    }
}
