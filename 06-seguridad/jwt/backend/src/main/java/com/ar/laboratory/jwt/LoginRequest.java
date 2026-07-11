package com.ar.laboratory.jwt;

/**
 * Cuerpo de la request de {@code POST /login}: credenciales en texto plano (demo).
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
public record LoginRequest(String username, String password) {
}
