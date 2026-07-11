# ADR-001 — Métricas/timing con AOP (`@Timed` propia)

- **Estado:** Aceptado
- **Fecha:** 2026-07-07
- **Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)
- **Contexto del módulo:** `patterns-lab/07-aop/aop-metrics`

## Contexto del módulo

Módulo didáctico y auto-contenido de la categoría **07 · AOP**. Muestra cómo instrumentar
métodos (duración + conteo) con un aspecto, en lugar de cronometrar a mano en cada método.

## Contexto

Medir latencia y frecuencia de métodos es esencial para diagnosticar rendimiento, pero hacerlo
manualmente en cada método es repetitivo, inconsistente y ensucia la lógica.

## Decisión

Definir la anotación propia **`@Timed`** y un **`@Aspect`** con advice **`@Around`** y pointcut
`@annotation(timed)` que cronometra con `System.nanoTime()` en un bloque `finally` y registra la
duración en un **`MetricsRegistry`** compartido (acumuladores thread-safe por métrica). Las
métricas se exponen en `GET /metrics-aop`. El aspecto se activa por `@ConditionalOnProperty`
(`aop.metrics.enabled`).

## Alternativas consideradas

1. **Instrumentación manual** por método — descartada por repetición e inconsistencia.
2. **Micrometer + Actuator/Prometheus** — la opción de producción; aquí se implementa a mano con
   fines didácticos para exponer el mecanismo AOP.
3. **Métricas solo de endpoints** (Actuator `http.server.requests`) — no cubre métodos internos.

## Consecuencias

**Positivas**
- Instrumentación uniforme y centralizada.
- Negocio libre de cronómetros.
- Métricas agregadas expuestas en un endpoint.

**Negativas / riesgos**
- Métricas en memoria (sin persistencia ni series temporales).
- Sin tags/percentiles como Micrometer.
- Overhead del proxy en cada llamada medida.

## Cumplimiento

- Solo se miden métodos anotados con `@Timed`.
- La medición ocurre en `finally` (cuenta también los fallos).
- El aspecto es desactivable por propiedad, sin tocar código.
