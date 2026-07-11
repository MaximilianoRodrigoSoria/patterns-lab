# ADR-001 — Aislar recursos con Bulkhead

- **Estado:** Aceptado
- **Fecha:** 2026-07-06
- **Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)
- **Contexto del módulo:** `patterns-lab/02-resiliencia/bulkhead`

## Contexto

Cuando varias dependencias comparten el mismo pool de hilos, una que se pone lenta acapara los
hilos y deja sin recursos al resto: una falla localizada se vuelve global.

## Decisión

Usar **Bulkhead** (Resilience4j): limitar las llamadas concurrentes por recurso
(`max-concurrent-calls`); si el compartimento está lleno, rechazar al instante (fallback). Un
bulkhead por dependencia según su criticidad.

## Alternativas consideradas

1. **Pool compartido sin límite** — descartado: una dependencia lenta hunde todo.
2. **Thread pools separados** — bulkhead de tipo thread-pool; más aislamiento, más overhead.
3. **Rate limiter** — controla tasa, no concurrencia; eje distinto, complementario.

## Consecuencias

**Positivas**
- Aísla fallas; el resto del sistema sigue respondiendo.

**Negativas / riesgos**
- Fragmenta la capacidad; cupos a dimensionar por recurso.
- Muy bajo rechaza legítimo; muy alto no protege.

## Cumplimiento

- Cupo de concurrencia por dependencia, con fallback.
- Se combina con circuit breaker y time limiter.
- Los cupos se ajustan por criticidad y por ambiente.
