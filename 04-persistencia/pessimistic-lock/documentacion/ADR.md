# ADR-001 — Control de concurrencia pesimista con SELECT ... FOR UPDATE

- **Estado:** Aceptado
- **Fecha:** 2026-07-07
- **Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)
- **Contexto del módulo:** `patterns-lab/04-persistencia/pessimistic-lock`

## Contexto del módulo

Un recurso escaso y muy disputado (una butaca puntual) no puede venderse dos veces. Bajo alta
contención, dejar competir y reintentar (optimista) genera demasiados choques.

## Contexto

Necesitamos que "verificar que está libre" y "marcar como reservada" sean atómicos y
serializados para la misma fila, sin depender de reintentos del cliente.

## Decisión

Usar **bloqueo pesimista** con `@Lock(LockModeType.PESSIMISTIC_WRITE)` en el método del
repositorio, que genera `SELECT ... FOR UPDATE`. La fila queda bloqueada en la base hasta el
commit; otra transacción que pida la misma butaca **espera su turno**. Al liberarse, ve la
butaca ya reservada y recibe **409 Conflict**.

## Alternativas consideradas

1. **Bloqueo optimista** (`@Version`) — ver el módulo `optimistic-lock`; mejor con baja contención,
   pero bajo alta disputa genera muchos reintentos.
2. **Cola / single-writer** — serializar por un actor o partición; más infraestructura.
3. **Restricción única + insert** de una reserva — válido, pero cambia el modelo de datos.

## Consecuencias

**Positivas**
- Serializa el acceso a la fila disputada: no se vende dos veces, sin reintentos.
- El chequeo y la escritura son atómicos dentro de la misma transacción.

**Negativas / riesgos**
- Reduce el paralelismo: las transacciones esperan el lock.
- Riesgo de **deadlocks** si se toman varios locks en distinto orden; y de esperas largas
  (conviene un `timeout` de lock en producción).

## Cumplimiento

- El lock se toma con `findByIdForUpdate` dentro de un método `@Transactional`.
- La transacción se mantiene **corta** para liberar el lock rápido.
- En producción se configura un timeout de adquisición del lock.
