# ADR-001 — Metaprogramación con reflection y anotaciones en runtime

- **Estado:** Aceptado
- **Fecha:** 2026-07-07
- **Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)
- **Contexto del módulo:** `patterns-lab/08-paradigmas/metaprogramming`

## Contexto

A veces el comportamiento debe derivarse de la **estructura** de los tipos (sus campos, métodos y
anotaciones) sin escribirlo a mano para cada clase: generar un schema, serializar, mapear a tablas,
rutear a un método por nombre. Hardcodear eso por clase no escala y acopla el framework al dominio.

## Decisión

Adoptar el paradigma de **metaprogramación** con **reflection** (`java.lang.reflect`) y una
**anotación custom** `@Describe` con `RetentionPolicy.RUNTIME`. Un `Introspector` descubre en
tiempo de ejecución los campos/métodos anotados y arma un "schema" dinámico, e **invoca métodos por
nombre**. Es el mismo mecanismo que usan Spring, Jackson y JPA por debajo.

## Alternativas consideradas

1. **Código explícito por clase** — simple y rápido, pero no escala ni generaliza.
2. **Annotation processors (compile-time, APT)** — generan código en compilación; más seguros y
   veloces en runtime, pero no descubren tipos dinámicamente.
3. **Bytecode/codegen** (ASM, ByteBuddy) — potente pero complejo.

## Consecuencias

**Positivas**
- Comportamiento genérico dirigido por metadata; base de frameworks; flexibilidad en runtime.

**Negativas / riesgos**
- Más lento que el acceso directo; rompe seguridad de tipos en compilación; riesgo de seguridad si
  se cargan clases/métodos por nombre desde input externo; peor con módulos/GraalVM native.

## Cumplimiento

- Las anotaciones a leer en runtime deben ser `RUNTIME`.
- Nunca resolver clases/métodos arbitrarios desde input externo: usar **allow-list**.
- Preferir **annotation processors** cuando la generación puede hacerse en compile-time.
