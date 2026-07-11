package com.ar.laboratory.aoplogging.example;

import java.time.LocalDateTime;

/**
 * Respuesta del endpoint de saludo. Es un {@code record} para mantener el ejemplo conciso.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
public record GreetingResponse(String message, LocalDateTime generatedAt) {
}
