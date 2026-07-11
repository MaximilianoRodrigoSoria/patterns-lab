# ADR-001 — Separar lectura y escritura con CQRS y proyección por eventos

- **Estado:** Aceptado
- **Fecha:** 2026-07-06
- **Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)
- **Contexto del módulo:** `patterns-lab/01-arquitectura/cqrs`

## Contexto

En el catálogo de productos, la escritura tiene reglas de negocio (invariantes de precio y
stock) mientras que la lectura necesita vistas denormalizadas y rápidas (precio formateado,
disponibilidad calculada). Un único modelo CRUD sirve a ambos de forma subóptima.

## Decisión

Aplicar **CQRS**: un modelo de **escritura** normalizado con invariantes y un modelo de
**lectura** denormalizado. El lado escritura publica **eventos de dominio**; una
**proyección** (`@EventListener`) los traduce a vistas en el read store. Las APIs se separan
en `/commands` y `/queries`.

En la demo la proyección es **síncrona** por determinismo; se documenta que en producción
suele ser **asíncrona** (mensajería), lo que implica **consistencia eventual**.

## Alternativas consideradas

1. **CRUD / modelo único** — más simple; descartado para el ejemplo porque no muestra la
   separación ni permite optimizar cada lado. Sigue siendo la opción correcta para dominios simples.
2. **Read replicas / vistas de BD** — separan lectura sin dos modelos de dominio; menos
   flexible para múltiples representaciones.
3. **Event Sourcing + CQRS** — más potente (log de eventos como fuente de verdad), pero
   agrega complejidad; se deja para el módulo `event-sourcing`.

## Consecuencias

**Positivas**
- Cada lado se optimiza y escala por separado.
- Posibilidad de múltiples read models para distintos consumidores.
- Código de cada lado más simple y enfocado.

**Negativas / riesgos**
- Más piezas y complejidad; dos modelos que mantener sincronizados.
- Consistencia eventual si la proyección es asíncrona.
- Duplicación de datos; requiere aplicarse por *bounded context*, no globalmente.

## Cumplimiento

- Controllers, servicios y stores están separados en paquetes `write` / `read`.
- El write model no referencia al read model; el puente son los eventos de dominio.
- La proyección es el único componente que escribe en el read store.
