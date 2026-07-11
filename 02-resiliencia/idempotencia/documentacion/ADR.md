# ADR-001 — Hacer seguras las reejecuciones con Idempotency-Key

- **Estado:** Aceptado
- **Fecha:** 2026-07-06
- **Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)
- **Contexto del módulo:** `patterns-lab/02-resiliencia/idempotencia`

## Contexto

En sistemas distribuidos las requests y los mensajes se repiten (timeouts+retry, entregas
at-least-once, doble click). Repetir una operación mutante duplica su efecto (doble cobro).

## Decisión

Aplicar **idempotencia** por `Idempotency-Key`: el cliente envía una clave única por intención;
el servidor guarda `clave → resultado` de forma atómica y, ante una clave ya vista, devuelve el
mismo resultado sin re-ejecutar. Store con unicidad y TTL (tabla/Redis en producción).

## Alternativas consideradas

1. **Operación naturalmente idempotente** — ideal cuando se puede diseñar (upsert/PUT).
2. **Unique constraint en la base** — deduplica a nivel datos; complementario.
3. **Dedupe por id de mensaje** — en consumidores de mensajería.

## Consecuencias

**Positivas**
- Reintentos y entregas at-least-once seguros; sin doble cobro.

**Negativas / riesgos**
- Store de claves con expiración y manejo de concurrencia (misma clave en paralelo).
- El cliente debe generar/reusar bien la clave.

## Cumplimiento

- La clave es obligatoria; el "chequear y crear" es atómico (`computeIfAbsent` / constraint).
- La respuesta indica `replayed` para trazabilidad.
- En producción, store con TTL y unicidad sobre la clave.
