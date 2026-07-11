# ADR-001 — Reintentar fallos transitorios con Retry (Resilience4j)

- **Estado:** Aceptado
- **Fecha:** 2026-07-06
- **Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)
- **Contexto del módulo:** `patterns-lab/02-resiliencia/retry`

## Contexto

Muchos fallos de red o de dependencias son transitorios y se resuelven con un segundo intento.
Fallar de inmediato degrada la experiencia cuando reintentar habría funcionado.

## Decisión

Usar **Retry** (Resilience4j) con `@Retry`: reintentar hasta `max-attempts` con una espera
entre intentos, reintentando **solo** excepciones transitorias, y cayendo a un **fallback** si
se agotan. La operación debe ser **idempotente** (o estar protegida por idempotency key).

## Alternativas consideradas

1. **No reintentar** — descartado: pierde éxitos ante fallos momentáneos.
2. **Reintentar todo a ciegas** — peligroso: castiga dependencias sobrecargadas y duplica efectos.
3. **DLQ / reintento asíncrono** — mejor para operaciones diferidas; complementario.

## Consecuencias

**Positivas**
- Resuelve transitorios de forma transparente.
- Simple: una anotación + config.

**Negativas / riesgos**
- Riesgo de duplicar efectos si no hay idempotencia.
- Suma latencia; puede castigar a una dependencia caída (mitigar con backoff+jitter y circuit breaker).

## Cumplimiento

- Se reintentan solo excepciones transitorias (`retry-exceptions`).
- Hay tope de intentos y fallback.
- Se combina con circuit breaker para fallos sostenidos.
