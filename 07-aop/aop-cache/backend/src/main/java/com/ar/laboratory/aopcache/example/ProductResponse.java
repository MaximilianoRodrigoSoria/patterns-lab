package com.ar.laboratory.aopcache.example;

/**
 * Respuesta del catalogo. El campo {@code computedAtMillis} deja ver si la respuesta
 * vino recalculada (cambia) o desde la cache (se mantiene igual entre llamadas).
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
public record ProductResponse(long id, String name, int priceCents, long computedAtMillis) {
}
