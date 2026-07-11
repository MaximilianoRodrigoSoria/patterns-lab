package com.ar.laboratory.pessimisticlock;

/**
 * La butaca ya estaba reservada cuando se obtuvo el lock. Se traduce a HTTP 409 Conflict.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
public class SeatAlreadyReservedException extends RuntimeException {

    public SeatAlreadyReservedException(String message) {
        super(message);
    }
}
