# ADR-001 — Aislar el dominio con Ports & Adapters (arquitectura hexagonal)

- **Estado:** Aceptado
- **Fecha:** 2026-07-06
- **Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)
- **Contexto del módulo:** `patterns-lab/01-arquitectura/hexagonal-architecture`

## Contexto

La lógica de negocio suele quedar acoplada al framework web y a la persistencia, lo que
dificulta testear, cambiar de tecnología y evolucionar el sistema.

## Decisión

Adoptar **arquitectura hexagonal (Ports & Adapters)**: el núcleo (dominio + aplicación) no
depende de ningún framework y define **puertos** (interfaces) de entrada y de salida. Los
detalles externos (web, persistencia) son **adaptadores** que implementan esos puertos. La
**regla de dependencia** hace que todo apunte hacia el núcleo. El wiring con Spring vive solo
en la capa de infraestructura.

## Alternativas consideradas

1. **Capas clásicas** (controller→service→repository con JPA) — simple pero acopla el dominio
   al framework; descartado para mostrar el aislamiento.
2. **Clean Architecture** — equivalente conceptual; se cubre en su propio módulo.
3. **Vertical slice** — organiza por feature; complementario, no excluyente.

## Consecuencias

**Positivas**
- Dominio independiente del framework y altamente testeable.
- Adaptadores intercambiables (memoria ↔ JPA ↔ mensajería) sin tocar el núcleo.
- Fronteras explícitas vía puertos.

**Negativas / riesgos**
- Más interfaces y wiring (ceremonia).
- Sobredimensionado para CRUD simple.
- Requiere disciplina para no filtrar tipos de framework al núcleo.

## Cumplimiento

- `domain` y `application` no importan Spring/JPA/web.
- Los adaptadores dependen del dominio (nunca al revés).
- El único punto que conoce Spring para el wiring del núcleo es `infrastructure/config/BeanConfig`.
