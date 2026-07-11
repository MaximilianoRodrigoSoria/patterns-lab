# ADR-001 — Proteger las llamadas remotas con un Circuit Breaker

- **Estado:** Aceptado
- **Fecha:** 2026-07-06
- **Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)
- **Contexto del módulo:** `patterns-lab/02-resiliencia/circuit-breaker`

## Contexto

Las llamadas a dependencias remotas pueden caerse o ponerse lentas. Seguir llamándolas agota
recursos (hilos, conexiones) y propaga el fallo en cascada por todo el sistema.

## Decisión

Envolver las llamadas con un **Circuit Breaker** (Resilience4j): si la tasa de fallo supera un
umbral, el circuito se **abre** y las llamadas hacen fail-fast hacia un **fallback**; tras una
espera pasa a **half-open** para probar la recuperación. Config por instancia en `application.yml`.

## Alternativas consideradas

1. **Sin protección** — descartado: riesgo de cascada.
2. **Solo retry** — útil para fallos transitorios, pero empeora la cascada ante fallos sostenidos.
3. **Circuit breaking en el service mesh** (Envoy) — válido a nivel red; acá se muestra a nivel app.

## Consecuencias

**Positivas**
- Evita cascadas y agotamiento de recursos; fail-fast.
- Da respiro a la dependencia caída.

**Negativas / riesgos**
- Umbrales a afinar; riesgo de abrir de más o de menos.
- El fallback puede ocultar problemas si no se monitorea.

## Cumplimiento

- El estado del circuito se expone (`/cb/state`) y por Actuator.
- El fallback degrada sin propagar la excepción.
- Se combina en el ecosistema con retry, timeout y bulkhead.
