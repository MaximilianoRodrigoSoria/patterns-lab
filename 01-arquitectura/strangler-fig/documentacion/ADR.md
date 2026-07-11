# ADR-001 — Modernizar el legacy con el patrón Strangler Fig

- **Estado:** Aceptado
- **Fecha:** 2026-07-06
- **Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)
- **Contexto del módulo:** `patterns-lab/01-arquitectura/strangler-fig`

## Contexto

Hay que reemplazar un sistema legacy grande. Reescribirlo de una sola vez (*big bang*) es
riesgoso: mucho tiempo sin entregar y un corte final peligroso.

## Decisión

Aplicar **Strangler Fig**: poner una **fachada** delante del legacy que enruta cada operación a
legacy o al sistema nuevo según un flag (`MigrationRouter`). Se migra **operación por
operación**; a medida que se reescribe una funcionalidad, se corta su tráfico al nuevo. Legacy
y nuevo coexisten hasta que el legacy queda sin uso y se retira.

## Alternativas consideradas

1. **Big bang rewrite** — descartado por riesgo y tiempo sin entregar.
2. **Branch by abstraction** — útil dentro de un mismo codebase; aquí se prefiere una fachada
   externa que enruta entre dos sistemas.
3. **Parallel run** — correr ambos y comparar; complementario, útil para validar antes del cutover.
4. **Canary por porcentaje** — variante: cortar por % de tráfico en vez de por operación.

## Consecuencias

**Positivas**
- Migración incremental, reversible y de bajo riesgo.
- Se entrega valor durante toda la transición.
- Cutover en caliente por operación.

**Negativas / riesgos**
- Complejidad temporal (fachada + dos sistemas).
- Riesgo de migración eterna si no se retira el legacy.
- Posible duplicación durante la coexistencia.

## Cumplimiento

- El cliente siempre habla con la fachada; el enrutamiento vive en `MigrationRouter`.
- El campo `servedBy` evidencia qué sistema atendió cada operación.
- El objetivo es dejar todas las operaciones en 'modern' y retirar el legacy.
