# ADR-001 — Control de concurrencia optimista con JPA @Version

- **Estado:** Aceptado
- **Fecha:** 2026-07-07
- **Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)
- **Contexto del módulo:** `patterns-lab/04-persistencia/optimistic-lock`

## Contexto del módulo

Varios usuarios pueden leer la misma fila y actualizarla casi al mismo tiempo. Sin control de
concurrencia, la última escritura pisa a la anterior sin enterarse: es el **lost update**.

## Contexto

Necesitamos evitar el lost update sin bloquear filas por adelantado (que degrada el throughput
en escenarios de baja contención). Preferimos detectar el conflicto al escribir.

## Decisión

Usar **bloqueo optimista** con una columna `@Version` en la entidad `Account`. Hibernate
incrementa la versión en cada UPDATE y agrega `WHERE version = ?`. Si la fila cambió, la
actualización afecta 0 filas y se lanza `ObjectOptimisticLockingFailureException`. En la API, el
PUT recibe la versión leída y devuelve **409 Conflict** cuando ya no coincide.

## Alternativas consideradas

1. **Bloqueo pesimista** (`SELECT ... FOR UPDATE`) — ver el módulo `pessimistic-lock`; mejor con
   alta contención, pero serializa y puede generar contención/deadlocks.
2. **Sin control** — simple pero incorrecto: se pierden actualizaciones.
3. **Comparar todos los campos** (dirty checking manual) — frágil y verboso frente a `@Version`.

## Consecuencias

**Positivas**
- Sin locks: alto throughput cuando los conflictos son raros.
- Detección de conflicto explícita y segura (nunca hay lost update).

**Negativas / riesgos**
- Ante conflicto el cliente debe **releer y reintentar** (lógica extra).
- Bajo alta contención hay muchos reintentos: ahí conviene el pesimista.

## Cumplimiento

- La columna `@Version` nunca se setea a mano; la gestiona el proveedor JPA.
- El endpoint de escritura viaja con la versión y mapea el conflicto a 409.
- Los clientes tratan el 409 releyendo el recurso antes de reintentar.
