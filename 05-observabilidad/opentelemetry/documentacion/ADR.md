# ADR-001 — Instrumentación de trazas con el modelo OpenTelemetry

- **Estado:** Aceptado
- **Fecha:** 2026-07-07
- **Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)
- **Contexto del módulo:** `patterns-lab/05-observabilidad/opentelemetry`

## Contexto del módulo

Módulo didáctico y auto-contenido que muestra el modelo de datos de OpenTelemetry (spans,
traces, context) sin depender de un collector ni de red.

## Contexto

Una request se descompone en muchas operaciones. Sin un modelo estándar para correlacionarlas
no se puede analizar la latencia ni la causa de un fallo extremo a extremo.

## Decisión

Adoptar el **modelo de OpenTelemetry**: descomponer cada operación en **spans** con un
`traceId` compartido, un `spanId` propio y un `parentSpanId` que arma el árbol, propagando el
**context** (span activo). En la demo se implementa un `InMemoryTracer`; en producción se usa el
**SDK de OpenTelemetry** con un exporter **OTLP**.

## Alternativas consideradas

1. **APM propietario (Datadog, New Relic)** — potente pero acopla el código al vendor.
2. **Sólo correlation-id + logs** — más simple, sin el árbol de tiempos por span.
3. **Zipkin/Jaeger nativos** — hoy convergen bajo OpenTelemetry.

## Consecuencias

**Positivas**
- Estándar vendor-neutral; una instrumentación, múltiples backends.
- Latencia descompuesta por paso; correlación con logs y métricas.

**Negativas / riesgos**
- Hay que instrumentar el código y operar un pipeline de trazas.
- Overhead: requiere estrategia de **sampling** en alto volumen.

## Cumplimiento

- Todo span comparte el `traceId` de su traza y referencia a su padre por `parentSpanId`.
- El contexto activo se propaga para enlazar padre e hijo (in-process en la demo).
- En producción, exportar por OTLP y muestrear los caminos no críticos.
