package com.ar.laboratory.saga.engine;

/**
 * Un paso de la saga. Cada paso sabe hacer dos cosas:
 * <ul>
 *   <li>{@link #execute(SagaContext)}: avanzar la transacción de negocio.</li>
 *   <li>{@link #compensate(SagaContext)}: deshacer lo que hizo {@code execute}, si un paso
 *       posterior falla (transacción compensatoria).</li>
 * </ul>
 *
 * <p>La saga es el patrón para manejar una transacción distribuida como una <b>secuencia de
 * transacciones locales</b>: no hay un commit/rollback global (2PC); en su lugar, si algo
 * falla, se ejecutan las compensaciones en orden inverso.</p>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
public interface SagaStep {

    /** Nombre del paso (aparece en la traza). */
    String name();

    /** Ejecuta la transacción local del paso. Lanza excepción si falla. */
    void execute(SagaContext context);

    /** Deshace la transacción local del paso. Debe ser idempotente y no fallar. */
    void compensate(SagaContext context);
}
