package com.ar.laboratory.outbox.repo;

import com.ar.laboratory.outbox.outbox.OutboxMessage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
public interface OutboxRepository extends JpaRepository<OutboxMessage, Long> {

    /** Los mensajes pendientes de publicar, en orden de creación (los que lee el relay). */
    List<OutboxMessage> findTop100ByPublishedFalseOrderByIdAsc();
}
