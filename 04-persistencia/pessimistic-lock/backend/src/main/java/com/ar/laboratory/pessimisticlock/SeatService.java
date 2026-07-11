package com.ar.laboratory.pessimisticlock;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Reserva una butaca bajo bloqueo pesimista.
 *
 * <p>{@code findByIdForUpdate} emite {@code SELECT ... FOR UPDATE}: mientras esta transacción no
 * commitea, ninguna otra puede leer-para-actualizar la misma fila. Así el chequeo "¿está libre?"
 * y la escritura "reservada" ocurren de forma atómica y serializada: la butaca no se vende dos
 * veces, sin depender de reintentos como el optimista.</p>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Service
public class SeatService {

    private final SeatRepository seats;

    public SeatService(SeatRepository seats) {
        this.seats = seats;
    }

    @Transactional
    public Seat reserve(String id, String customer) {
        // SELECT ... FOR UPDATE: bloquea la fila hasta el commit.
        Seat seat = seats.findByIdForUpdate(id)
                .orElseThrow(() -> new IllegalArgumentException("Butaca inexistente: " + id));

        if (seat.isReserved()) {
            throw new SeatAlreadyReservedException(
                    "La butaca " + id + " ya fue reservada por " + seat.getReservedBy() + ".");
        }

        seat.reserveFor(customer);
        return seats.save(seat);
    }

    @Transactional(readOnly = true)
    public Seat get(String id) {
        return seats.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Butaca inexistente: " + id));
    }
}
