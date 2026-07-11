# ADR-001 — Resolver el cálculo del carrito con programación funcional

- **Estado:** Aceptado
- **Fecha:** 2026-07-07
- **Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)
- **Contexto del módulo:** `patterns-lab/08-paradigmas/functional`

## Contexto

El lab necesita un ejemplo mínimo del paradigma **funcional** que resuelva el mismo problema de
negocio (total de un carrito con descuentos) que el resto de los paradigmas, para enseñar el
contraste de estilo.

## Decisión

Resolver el cálculo con **funciones puras** declaradas como `Function`/`BiFunction`, **datos
inmutables** (`Item` como record), `Stream` con `map`/`filter`/`reduce` y **composición** de
funciones (`andThen`). Sin bucles ni mutación: se describe el **QUÉ** (la transformación).

## Alternativas consideradas

1. **Imperativo/procedural** — pasos que mutan estado (es otro módulo del lab).
2. **Orientado a objetos** — objetos con comportamiento (es otro módulo).
3. **Lógico / por reglas** — hechos + reglas e inferencia (es otro módulo).

## Consecuencias

**Positivas**
- Funciones puras → testeo y razonamiento local triviales; inmutabilidad → concurrencia segura.

**Negativas / riesgos**
- Java es funcional "a medias" (verbosidad); manejar efectos (I/O) requiere disciplina.

## Cumplimiento

- Las funciones no mutan estado ni producen efectos secundarios (son puras).
- El pipeline se arma por composición (`applyDiscount.andThen(APPLY_SHIPPING)`).
- El resultado numérico coincide con el de los otros paradigmas (misma regla de negocio).
