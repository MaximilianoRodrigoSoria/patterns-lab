package com.ar.laboratory.pessimisticlock;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

/**
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
public interface SeatRepository extends JpaRepository<Seat, String> {

    /**
     * Lee la butaca tomando un <b>bloqueo de escritura</b> (SELECT ... FOR UPDATE). La fila
     * queda bloqueada en la base hasta que la transacción actual commitea: otra transacción que
     * pida la misma butaca con este método espera. Ese es el corazón del bloqueo pesimista.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from Seat s where s.id = :id")
    Optional<Seat> findByIdForUpdate(@Param("id") String id);
}
