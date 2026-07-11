# ADR-001 — Logs estructurados en JSON con logback + MDC

- **Estado:** Aceptado
- **Fecha:** 2026-07-07
- **Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)
- **Contexto del módulo:** `patterns-lab/05-observabilidad/structured-logging`

## Contexto del módulo

Módulo didáctico y auto-contenido: emite cada log como JSON con campos de MDC, sin depender de
librerías de red.

## Contexto

Los logs en texto libre son fáciles de escribir pero difíciles de buscar, filtrar y correlacionar.
En microservicios se necesita explotarlos por campo en un agregador.

## Decisión

Emitir cada evento como **JSON** con campos fijos (`timestamp`, `level`, `logger`, `message`) y
campos de contexto tomados del **MDC** (`traceId`, `userId`). El encoder se define en
`logback-spring.xml` con un **pattern JSON manual** (sin `net.logstash`) para no depender de red.

## Alternativas consideradas

1. **Texto plano con pattern** — legible pero poco explotable.
2. **logstash-logback-encoder** — robusto, a costa de una dependencia.
3. **Sólo métricas** — agregados, sin el detalle por evento.

## Consecuencias

**Positivas**
- Logs buscables/filtrables por campo; contexto en cada línea; correlación con trazas.

**Negativas / riesgos**
- Más verboso; requiere backend que indexe; riesgo de fugar contexto si no se limpia el MDC.

## Cumplimiento

- El MDC se puebla al inicio de la operación y se limpia en un `finally`.
- El pattern incluye `%X{traceId}` y `%X{userId}`, y escapa comillas del mensaje.
- El proceso emite a `stdout`, listo para recolección centralizada.
