# ADR-001 — Métricas con Micrometer + Actuator (formato Prometheus)

- **Estado:** Aceptado
- **Fecha:** 2026-07-07
- **Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)
- **Contexto del módulo:** `patterns-lab/05-observabilidad/metrics`

## Contexto del módulo

Módulo didáctico y auto-contenido: instrumenta un endpoint con counter, timer y gauge y los
expone en formato Prometheus vía Actuator.

## Contexto

Operar un servicio requiere ver tendencias agregadas (throughput, latencia p99, saturación) que
logs y trazas no dan de forma barata.

## Decisión

Instrumentar con **Micrometer** (counter, timer, gauge) y exponer en `/actuator/prometheus` con
el **registry de Prometheus**. Prometheus scrapea y Grafana grafica/alerta.

## Alternativas consideradas

1. **Sólo logs/trazas** — detalle por evento, sin agregados baratos.
2. **StatsD / push gateway** — modelo push en vez del pull de Prometheus.
3. **APM propietario** — integrado pero acoplado al vendor.

## Consecuencias

**Positivas**
- Base de dashboards, alertas y SLOs; alimenta autoescalado; código desacoplado del backend.

**Negativas / riesgos**
- Las métricas agregan (pierden el detalle por request); la cardinalidad alta encarece.

## Cumplimiento

- Los medidores se registran una vez en el `MeterRegistry` y se actualizan por operación.
- Se expone `prometheus` en la lista de endpoints de Actuator.
- Se cuida la cardinalidad de los tags para no explotar el costo.
