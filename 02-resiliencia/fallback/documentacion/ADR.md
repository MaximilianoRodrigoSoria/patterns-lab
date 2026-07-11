# ADR-001 — Degradar con Fallback en vez de fallar

- **Estado:** Aceptado
- **Fecha:** 2026-07-06
- **Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)
- **Contexto del módulo:** `patterns-lab/02-resiliencia/fallback`

## Contexto

Un fallo en una fuente de datos no debería ser un error total para el usuario cuando existe una
alternativa razonable (cache, default, versión reducida).

## Decisión

Aplicar **Fallback** (degradación elegante) con una cadena de niveles: personalizado → cache →
estático. La primaria se intenta primero; si falla, se sirve la cache; si no hay, un default
siempre disponible. Priorizar **disponibilidad** cuando "algo aproximado" es mejor que "nada".

## Alternativas consideradas

1. **Fail-fast** — correcto cuando degradar es peligroso (saldos, cobros); acá se prefiere degradar.
2. **Solo cache** — útil, pero el fallback la usa como uno de los niveles.
3. **Read replicas** — a nivel datos; complementario.

## Consecuencias

**Positivas**
- Disponibilidad y mejor experiencia ante fallos parciales.

**Negativas / riesgos**
- Sirve datos viejos/genéricos; puede ocultar problemas si no se monitorea.
- No aplica cuando un dato incorrecto es peligroso.

## Cumplimiento

- El campo `source` expone qué nivel respondió (para monitorear).
- Se cachean respuestas buenas para servir stale.
- Donde la corrección es innegociable, se elige fail-fast.
