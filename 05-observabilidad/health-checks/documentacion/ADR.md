# ADR-001 — Health checks con Actuator (indicator custom + liveness/readiness)

- **Estado:** Aceptado
- **Fecha:** 2026-07-07
- **Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)
- **Contexto del módulo:** `patterns-lab/05-observabilidad/health-checks`

## Contexto del módulo

Módulo didáctico y auto-contenido: un HealthIndicator custom y las probes de liveness/readiness
sobre Actuator, con un toggle para degradar la dependencia en runtime.

## Contexto

Un orquestador necesita decidir, sin humanos, si reiniciar un pod y si enrutarle tráfico. Un
check binario no distingue "vivo" de "listo".

## Decisión

Exponer la salud con **Actuator**, un **HealthIndicator custom** (`inventory`) y dos probes:
**liveness** (livenessState) para decidir reinicios y **readiness** (readinessState + indicators)
para decidir el enrutamiento. Las dependencias externas van sólo en **readiness**.

## Alternativas consideradas

1. **Ping TCP/HTTP simple** — sabe si el puerto responde, no la salud de dependencias.
2. **Solo métricas/alertas** — para monitoreo humano, no para el scheduler.
3. **Probes por `exec`** — comando en vez de HTTP; más opaco.

## Consecuencias

**Positivas**
- Decisiones correctas del scheduler; rolling deploys sin downtime; auto-recuperación.

**Negativas / riesgos**
- Probes mal diseñadas causan reinicios en loop o flapping; exponer detalles puede filtrar info.

## Cumplimiento

- Liveness liviana y sólo del proceso; readiness con dependencias externas.
- El indicator custom se incluye en el grupo readiness, no en liveness.
- `show-details` controlado según el entorno.
