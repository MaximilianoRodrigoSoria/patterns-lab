# ADR-001 — Resolver el cálculo del carrito con un motor de reglas (paradigma lógico)

- **Estado:** Aceptado
- **Fecha:** 2026-07-07
- **Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)
- **Contexto del módulo:** `patterns-lab/08-paradigmas/logic-rules`

## Contexto

El lab necesita un ejemplo mínimo del paradigma **lógico / declarativo por reglas** que resuelva el
mismo problema de negocio (total de un carrito con descuentos) que el resto de los paradigmas, para
enseñar el contraste de estilo.

## Decisión

Declarar el negocio como **HECHOS** y **REGLAS** (condición → conclusión) y resolverlo con un
**motor de inferencia** por *forward chaining* (`RulesEngine`) que encadena reglas hasta un **punto
fijo**. Se describe el **QUÉ** (las reglas), no el **CÓMO** (el algoritmo). Simula, en pequeño, la
idea de Prolog/Datalog y de motores como Drools.

## Alternativas consideradas

1. **Imperativo/procedural** — pasos que mutan estado (es otro módulo del lab).
2. **Orientado a objetos** — objetos con comportamiento (es otro módulo).
3. **Funcional** — funciones puras y composición (es otro módulo).
4. **Motor real (Drools)** — más potente, pero excede el alcance didáctico y auto-contenido.

## Consecuencias

**Positivas**
- Las políticas quedan explícitas y editables sin reescribir el flujo; se separan de la mecánica.

**Negativas / riesgos**
- Debugging propio, riesgo de reglas contradictorias/bucles y overhead frente a un simple `if`.

## Cumplimiento

- Las condiciones usan `!has(...)` para registrar sólo hechos nuevos y garantizar terminación (fixpoint).
- Cambiar una política es editar/agregar una `Rule`, no el motor.
- El resultado numérico coincide con el de los otros paradigmas (misma regla de negocio).
