# ADR-001 — Paralelismo con CompletableFuture y virtual threads (Java 21)

- **Estado:** Aceptado
- **Fecha:** 2026-07-07
- **Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)
- **Contexto del módulo:** `patterns-lab/08-paradigmas/concurrent`

## Contexto

Cuando una request debe hacer N trabajos independientes con espera de I/O (llamar a varios servicios,
leer varias fuentes), ejecutarlos **en secuencia** suma latencias: el tiempo total es la suma de
todos. Además, el estado compartido mutable entre hilos abre la puerta a **race conditions**.

## Decisión

Adoptar el **paradigma concurrente/paralelo**: modelar cada trabajo como una tarea y ejecutarlas a
la vez con **`CompletableFuture`** sobre un **`ExecutorService`**, combinando resultados con
`allOf(...).join()`. Para tareas con mucha espera de I/O se usan los **virtual threads** de Java 21
(`Executors.newVirtualThreadPerTaskExecutor()`), que permiten miles de hilos a costo mínimo. El
estado compartido se protege con tipos atómicos (`AtomicInteger`).

## Alternativas consideradas

1. **Ejecución secuencial** — simple, pero la latencia total es la suma de las tareas.
2. **Pool fijo de platform threads** — paralelismo acotado por el tamaño del pool; caro por hilo.
3. **Programación reactiva (WebFlux)** — no bloqueante, otro modelo mental (ver módulo `reactive`).

## Consecuencias

**Positivas**
- Latencia total ≈ la de la tarea más lenta; virtual threads escalan la I/O sin tunear pools.

**Negativas / riesgos**
- Complejidad: race conditions, deadlocks, visibilidad de memoria; testing no determinista.
- El paralelismo real está acotado por los núcleos (para CPU-bound) y por recursos externos.

## Cumplimiento

- Nunca compartir estado mutable sin protección (atómicos, locks o inmutabilidad).
- Cerrar los `ExecutorService` (try-with-resources en virtual threads).
- Distinguir cargas I/O-bound (virtual threads) de CPU-bound (pool acotado a núcleos).
