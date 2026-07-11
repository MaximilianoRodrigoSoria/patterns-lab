# ADR-001 — Resolver el cálculo del carrito con programación orientada a objetos

- **Estado:** Aceptado
- **Fecha:** 2026-07-07
- **Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)
- **Contexto del módulo:** `patterns-lab/08-paradigmas/object-oriented`

## Contexto

El lab necesita un ejemplo mínimo del paradigma **orientado a objetos** que resuelva el mismo
problema de negocio (total de un carrito con descuentos) que el resto de los paradigmas, para
enseñar el contraste de estilo y los 4 pilares.

## Decisión

Modelar el dominio con **objetos que encapsulan estado y comportamiento**: `Item` y `Cart`, y una
jerarquía de `Discount` (interfaz) con `PercentageDiscount` y `FixedDiscount`. El `Cart` aplica los
descuentos de forma **polimórfica**. Se ejercitan abstracción, encapsulamiento, herencia y
polimorfismo.

## Alternativas consideradas

1. **Imperativo/procedural** — pasos que mutan estado (es otro módulo del lab).
2. **Funcional** — funciones puras y composición (es otro módulo).
3. **Lógico / por reglas** — hechos + reglas e inferencia (es otro módulo).

## Consecuencias

**Positivas**
- Modela el dominio de forma natural, con alta cohesión y extensibilidad por polimorfismo (Open/Closed).

**Negativas / riesgos**
- Más ceremonia que un script; la herencia mal usada acopla y el estado mutable complica la concurrencia.

## Cumplimiento

- Nuevos descuentos se agregan implementando `Discount`, sin tocar `Cart` (Open/Closed).
- El estado de `Cart`/`Item` queda encapsulado tras métodos.
- El resultado numérico coincide con el de los otros paradigmas (misma regla de negocio).
