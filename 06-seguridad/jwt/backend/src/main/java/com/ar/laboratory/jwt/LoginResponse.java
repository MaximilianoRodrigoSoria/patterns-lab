package com.ar.laboratory.jwt;

/**
 * Cuerpo de la respuesta de {@code POST /login}: el JWT HS256 recién emitido.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
public record LoginResponse(String token) {
}
