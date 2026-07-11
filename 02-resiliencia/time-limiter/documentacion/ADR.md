# ADR-001 — Acotar la latencia con un Time Limiter

- **Estado:** Aceptado
- **Fecha:** 2026-07-06
- **Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)
- **Contexto del módulo:** `patterns-lab/02-resiliencia/time-limiter`

## Contexto

Una dependencia lenta puede ser peor que una caída: mantiene hilos y conexiones esperando y
agota los pools, frenando a todo el sistema.

## Decisión

Usar **Time Limiter** (Resilience4j): fijar un `timeout-duration`; si la operación async no
responde a tiempo, cancelarla y devolver un **fallback**. Se aplica sobre métodos que devuelven
`CompletableFuture`.

## Alternativas consideradas

1. **Sin timeout** — descartado: riesgo de colgarse y agotar recursos.
2. **Timeouts del cliente HTTP/DB** — primera línea, más simple; se combinan.
3. **Deadlines propagados (gRPC)** — de punta a punta; ideal en ecosistemas gRPC.

## Consecuencias

**Positivas**
- Libera recursos; respeta SLAs de latencia; fail-fast.

**Negativas / riesgos**
- Cancelar puede dejar trabajo a medias (consistencia).
- Timeout mal elegido corta operaciones legítimas.

## Cumplimiento

- La operación se modela como cancelable (async).
- Hay fallback ante timeout; por debajo, timeouts del cliente HTTP/DB.
- Se combina con circuit breaker y bulkhead.
