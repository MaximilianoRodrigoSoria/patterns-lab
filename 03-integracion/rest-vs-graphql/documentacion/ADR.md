# ADR-001 — Estilo de API: REST vs GraphQL

- **Estado:** Aceptado (guía de decisión)
- **Fecha:** 2026-07-07
- **Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)
- **Contexto del módulo:** `patterns-lab/03-integracion/rest-vs-graphql`

## Contexto

Clientes heterogéneos (web/mobile) consumen el mismo dominio pero necesitan formas distintas
de los datos. Con REST puro aparece over-fetching (llega de más) y under-fetching (N+1 de red).

## Decisión

Usar **REST** como default para recursos simples y cacheables, y **GraphQL** (o un **BFF**) en el
borde cuando el cliente necesita **elegir los campos** y **componer grafos** en una sola llamada.
El demo expone ambos estilos sobre el mismo `Catalog` para evidenciar el trade-off.

## Alternativas consideradas

1. **Solo REST** — simple y cacheable, pero over/under-fetching y proliferación de endpoints.
2. **Solo GraphQL** — flexible, pero costo operativo (esquema, resolvers, control de complejidad).
3. **BFF** — un backend por frontend arma la forma exacta (ver módulo `backend-for-frontend`).
4. **gRPC** — tipado para tráfico interno (ver módulo `grpc`).

## Consecuencias

**Positivas**
- El cliente pide lo justo; menos ancho de banda y menos round-trips.

**Negativas / riesgos**
- GraphQL: caching HTTP más complejo, queries costosas (limitar profundidad/complejidad), N+1 en resolvers (DataLoader).

## Cumplimiento

- REST para lo público simple y cacheable; GraphQL/BFF para composición y selección de campos.
- Si se adopta GraphQL: límites de profundidad/complejidad y DataLoader obligatorios.
