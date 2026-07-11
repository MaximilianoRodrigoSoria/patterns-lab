# ADR-001 — Resolver el cálculo del carrito con estilo imperativo/procedural

- **Estado:** Aceptado
- **Fecha:** 2026-07-07
- **Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)
- **Contexto del módulo:** `patterns-lab/08-paradigmas/imperative-procedural`

## Contexto

El lab necesita un ejemplo mínimo del paradigma **imperativo/procedural** que resuelva el mismo
problema de negocio (total de un carrito con descuentos) que el resto de los paradigmas, para
enseñar el contraste de estilo.

## Decisión

Implementar el cálculo como **procedimientos** (`CartProcedures`, métodos estáticos) que recorren
**arreglos paralelos** con bucles `for`, acumulan en **variables temporales** y mutan el resultado
paso a paso. Se describe el **CÓMO** del algoritmo.

## Alternativas consideradas

1. **Orientado a objetos** — objetos con comportamiento (es otro módulo del lab).
2. **Funcional** — funciones puras y composición (es otro módulo).
3. **Lógico / por reglas** — hechos + reglas e inferencia (es otro módulo).

## Consecuencias

**Positivas**
- Directo, intuitivo y con control fino; curva de aprendizaje baja.

**Negativas / riesgos**
- La mutación de estado dispersa dificulta el testeo y escala mal en lógica compleja.

## Cumplimiento

- El cálculo vive en `CartProcedures` con bucles y variables temporales explícitas.
- `GET /trace` expone la mutación paso a paso con fines didácticos.
- El resultado numérico coincide con el de los otros paradigmas (misma regla de negocio).
