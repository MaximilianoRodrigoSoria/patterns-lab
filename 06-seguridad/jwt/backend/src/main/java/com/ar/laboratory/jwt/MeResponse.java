package com.ar.laboratory.jwt;

/**
 * Cuerpo de la respuesta de {@code GET /me}: identidad resuelta a partir del JWT
 * validado por {@link JwtAuthFilter}.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
public record MeResponse(String user, String role) {
}
