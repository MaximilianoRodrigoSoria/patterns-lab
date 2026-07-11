# ADR-001 — Organizar el sistema con Clean Architecture (Dependency Rule)

- **Estado:** Aceptado
- **Fecha:** 2026-07-06
- **Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)
- **Contexto del módulo:** `patterns-lab/01-arquitectura/clean-architecture`

## Contexto

Se busca un núcleo de negocio testeable e independiente del framework, la base de datos y la
UI, con fronteras claras que permitan cambiar la tecnología sin reescribir las reglas.

## Decisión

Adoptar **Clean Architecture**: capas concéntricas (Entities → Use Cases → Interface Adapters
→ Frameworks & Drivers) y la **Dependency Rule** (el código fuente depende solo hacia adentro).
El caso de uso se implementa como un **Interactor** detrás de un **input boundary**, entrega su
resultado por un **output boundary** a un **presenter**, y accede a la persistencia por un
**gateway** (port). Cada capa tiene su propio modelo (HTTP request ≠ request model ≠ entity ≠
view model). El wiring con Spring vive en la capa externa.

## Alternativas consideradas

1. **Capas clásicas** — simples pero acoplan el negocio al framework; descartado para el ejemplo.
2. **Hexagonal** — equivalente; se cubre en su módulo. Clean enfatiza boundaries y casos de uso.
3. **Vertical slice** — complementario; organiza por feature.

## Consecuencias

**Positivas**
- Núcleo independiente y muy testeable (sin Spring ni web en los tests del interactor).
- Detalles externos reemplazables sin tocar entities ni use cases.
- Fronteras explícitas y modelos por capa.

**Negativas / riesgos**
- Ceremonia: boundaries, modelos request/response, presenter y mapeos.
- Sobrediseño para CRUD simple.
- Requiere disciplina para no filtrar tipos de framework hacia adentro.

## Cumplimiento

- `entities` y `usecase` no importan Spring/web.
- El controller depende de boundaries, no del interactor concreto.
- El gateway lo define el caso de uso y lo implementa un adaptador externo.
- El único punto que arma el interactor con Spring es `config/BeanConfig`.
