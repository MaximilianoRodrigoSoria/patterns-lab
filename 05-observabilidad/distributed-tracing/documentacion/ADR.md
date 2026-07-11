# ADR-001 — Trazado distribuido propagando el traceId entre servicios

- **Estado:** Aceptado
- **Fecha:** 2026-07-07
- **Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)
- **Contexto del módulo:** `patterns-lab/05-observabilidad/distributed-tracing`

## Contexto del módulo

Módulo didáctico y auto-contenido: dos "servicios" en el mismo proceso muestran cómo una traza
atraviesa fronteras de servicio propagando el contexto.

## Contexto

Una request que cruza varios servicios se ve aislada en cada uno. Sin un identificador común
propagado, no se puede reconstruir el camino completo ni ubicar dónde se fue el tiempo.

## Decisión

Propagar el **contexto de traza** (`traceId` + `parentSpanId`) del servicio emisor al receptor.
El receptor crea su span con el **mismo `traceId`** y como padre el span del emisor. En
producción el contexto viaja en el header **`traceparent`** (W3C Trace Context).

## Alternativas consideradas

1. **Correlation ID** — propaga un id por logs, sin el árbol de tiempos por span.
2. **APM propietario** — propagación automática pero acoplada al vendor.
3. **No propagar** — trazas locales por servicio, imposibles de coser.

## Consecuencias

**Positivas**
- Camino completo de la request reconstruible; se ubica el servicio culpable.
- Estándar interoperable (W3C Trace Context) entre distintos stacks.

**Negativas / riesgos**
- Cada integración (HTTP, colas, gRPC) debe propagar el contexto.
- Un servicio que no propaga corta la cadena de la traza.

## Cumplimiento

- El servicio de entrada abre el `traceId` y su span raíz.
- Toda llamada saliente serializa el contexto en un header.
- Todo servicio receptor continúa la traza con el `traceId` recibido.
