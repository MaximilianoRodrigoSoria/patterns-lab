# ADR-001 — Limitar el consumo con un Rate Limiter

- **Estado:** Aceptado
- **Fecha:** 2026-07-06
- **Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)
- **Contexto del módulo:** `patterns-lab/02-resiliencia/rate-limiter`

## Contexto

Un recurso con capacidad finita puede saturarse ante un pico o un cliente abusivo, afectando a
todos. Hace falta acotar el ritmo de llamadas.

## Decisión

Usar un **Rate Limiter** (Resilience4j): permitir hasta `limit-for-period` llamadas por
`limit-refresh-period`; al superarlo, rechazar (fallback 429-like) o esperar según
`timeout-duration`. Config por instancia en `application.yml`.

## Alternativas consideradas

1. **Sin límite** — descartado: riesgo de saturación/abuso.
2. **Bulkhead** — limita concurrencia, no tasa; eje distinto, complementario.
3. **Rate limiting en el gateway** — la opción de producción por IP/API key; se combina.

## Consecuencias

**Positivas**
- Protege el recurso; reparto justo y cuotas.
- Simple de ajustar.

**Negativas / riesgos**
- Riesgo de rechazar tráfico legítimo si el límite es bajo.
- Rate limiting distribuido necesita estado compartido (Redis).

## Cumplimiento

- El fallback comunica el rechazo (idealmente 429 + Retry-After).
- Los límites se definen por instancia y se pueden ajustar por ambiente.
- Se complementa con rate limiting en el borde (gateway).
