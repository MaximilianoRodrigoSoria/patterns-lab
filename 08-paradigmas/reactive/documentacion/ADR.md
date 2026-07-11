# ADR-001 — Paradigma reactivo con WebFlux + Project Reactor

- **Estado:** Aceptado
- **Fecha:** 2026-07-07
- **Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)
- **Contexto del módulo:** `patterns-lab/08-paradigmas/reactive`

## Contexto

En cargas con mucha I/O concurrente (miles de conexiones esperando red o base de datos), el modelo
imperativo bloqueante "un hilo por request" desperdicia hilos que quedan dormidos esperando, y no
escala en memoria ni en context-switching.

## Decisión

Adoptar el **paradigma reactivo** con **Spring WebFlux** y **Project Reactor** (`Mono`/`Flux`):
pipelines **asíncronos y no bloqueantes** sobre un event loop de Netty, con **backpressure** (el
consumidor pide a su ritmo) y **operadores** componibles (map, flatMap, filter, zip). Se usa
`spring-boot-starter-webflux` (no `-web`, que es servlet/bloqueante).

## Alternativas consideradas

1. **Imperativo bloqueante (Spring MVC)** — más simple y familiar; suficiente para tráfico moderado.
2. **Virtual threads (Java 21)** — concurrencia alta con código bloqueante de estilo imperativo.
3. **Callbacks / CompletableFuture** — async sin el álgebra de operadores ni backpressure de Reactor.

## Consecuencias

**Positivas**
- Escala con pocos hilos ante alta concurrencia de I/O; backpressure integrado; pipelines componibles.

**Negativas / riesgos**
- Curva de aprendizaje alta; stack traces difíciles; todo el camino debe ser no bloqueante (una
  llamada bloqueante contamina el event loop).

## Cumplimiento

- No introducir llamadas bloqueantes en el event loop (o aislarlas en un `Scheduler`).
- Los publishers son lazy: nada se ejecuta sin `subscribe`.
- Tests con `StepVerifier` y tiempo virtual, sin `Thread.sleep`.
