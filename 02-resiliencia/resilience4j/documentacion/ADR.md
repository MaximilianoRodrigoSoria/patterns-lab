# ADR-001 — Usar Resilience4j como caja de herramientas de resiliencia

- **Estado:** Aceptado
- **Fecha:** 2026-07-06
- **Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)
- **Contexto del módulo:** `patterns-lab/02-resiliencia/resilience4j`

## Contexto

Los servicios hacen llamadas remotas a dependencias inestables. Ningún patrón de resiliencia
alcanza solo; se necesitan varios combinados y una librería moderna para Spring Boot 3.

## Decisión

Adoptar **Resilience4j** (liviana, funcional) para retry, circuit breaker, rate limiter, time
limiter, bulkhead y fallback, aplicados de forma **declarativa** con anotaciones y combinables
respetando el orden de aspectos (Retry externo → Bulkhead interno). Métricas por Actuator.

## Alternativas consideradas

1. **Hystrix** — en mantenimiento; descartado para proyectos nuevos.
2. **Spring Retry** — solo retry; insuficiente.
3. **Service mesh** — resiliencia a nivel red; complementaria, más infra.

## Consecuencias

**Positivas**
- Kit completo y consistente; declarativo; métricas listas.

**Negativas / riesgos**
- Requiere entender el orden de aspectos y afinar parámetros.
- No reemplaza la resiliencia de infraestructura.

## Cumplimiento

- Cada patrón se configura por instancia en `application.yml`.
- Al combinar, un solo fallback en el aspecto externo.
- Cada módulo dedicado de la categoría profundiza en un patrón.
