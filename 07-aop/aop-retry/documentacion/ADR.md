# ADR-001 — Reintentos declarativos con AOP (`@Retryable` propia)

- **Estado:** Aceptado
- **Fecha:** 2026-07-07
- **Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)
- **Contexto del módulo:** `patterns-lab/07-aop/aop-retry`

## Contexto del módulo

Módulo didáctico y auto-contenido de la categoría **07 · AOP**. Muestra cómo reintentar un
método ante fallos transitorios con un aspecto, en vez de escribir el bucle de retry a mano.

## Contexto

Los fallos transitorios (timeouts, 503, locks momentáneos) suelen resolverse reintentando.
Codificar el bucle (contador, catch, sleep, re-lanzar) en cada método es repetitivo y frágil.

## Decisión

Definir la anotación propia **`@Retryable(maxAttempts, backoffMillis)`** y un **`@Aspect`** con
advice **`@Around`** y pointcut `@annotation(retryable)` que ejecuta `proceed()` en un bucle hasta
`maxAttempts`, con **backoff lineal** entre intentos, y re-lanza la última excepción si se agotan.
Cada intento se registra en un `RetryLog`. El aspecto se activa por `@ConditionalOnProperty`
(`aop.retry.enabled`).

## Alternativas consideradas

1. **Bucle de retry manual** por método — descartado por repetición y fragilidad.
2. **Spring Retry / Resilience4j** — las opciones de producción (jitter, clasificación de
   excepciones, circuit breaker); aquí se implementa a mano con fines didácticos.
3. **Sin reintento** — falla al primer error transitorio; peor experiencia.

## Consecuencias

**Positivas**
- Resiliencia ante fallos transitorios sin ensuciar el negocio.
- Política de reintento centralizada y declarativa.
- Traza de intentos observable.

**Negativas / riesgos**
- Riesgoso con operaciones no idempotentes (duplicación).
- Sin jitter ni circuit breaker (riesgo de retry storm).
- El backoff bloquea el hilo.

## Cumplimiento

- Solo se reintentan métodos anotados con `@Retryable`.
- Al agotar los intentos, se re-lanza la última excepción (se traduce a 500).
- El aspecto es desactivable por propiedad; usar con idempotencia en producción.
