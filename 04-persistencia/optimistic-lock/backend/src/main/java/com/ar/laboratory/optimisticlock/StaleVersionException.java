package com.ar.laboratory.optimisticlock;

/**
 * Se lanza cuando la versión enviada por el cliente ya no coincide con la de la base:
 * otra transacción actualizó la fila primero. Se traduce a HTTP 409 Conflict.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
public class StaleVersionException extends RuntimeException {

    public StaleVersionException(String message) {
        super(message);
    }
}
