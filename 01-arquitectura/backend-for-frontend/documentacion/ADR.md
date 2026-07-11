# ADR-001 — Un Backend for Frontend por tipo de cliente

- **Estado:** Aceptado
- **Fecha:** 2026-07-06
- **Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)
- **Contexto del módulo:** `patterns-lab/01-arquitectura/backend-for-frontend`

## Contexto

La pantalla home de la app móvil necesita datos de tres servicios (users, orders,
recommendations). Si el cliente los pide por separado, hace muchas llamadas y recibe datos de
más, con lógica de composición en el dispositivo.

## Decisión

Crear un **BFF por tipo de cliente**: un backend dedicado (aquí, el móvil) que agrega las
llamadas del lado del servidor y devuelve una respuesta **a medida** de esa pantalla. Reduce
round-trips, adapta el payload al dispositivo y desacopla la evolución del frontend.

## Alternativas consideradas

1. **Cliente orquesta** — simple pero chatty y acoplado; descartado para pantallas ricas.
2. **API Gateway con agregación** — agrega en el borde sin backend por cliente; válido, menos
   flexible para tailoring por dispositivo.
3. **GraphQL** — el cliente elige los campos; alternativa fuerte cuando prima la flexibilidad.

## Consecuencias

**Positivas**
- Menos round-trips y payloads a medida.
- Cada frontend evoluciona con su BFF.
- La complejidad de orquestación queda del lado del servidor.

**Negativas / riesgos**
- Un backend más por cliente (código + despliegue).
- Riesgo de duplicación entre BFFs y de meter lógica de negocio.

## Cumplimiento

- El BFF solo agrega/adapta; la lógica de negocio vive en los servicios.
- Un endpoint por pantalla/cliente; en producción, un BFF por dispositivo.
- Los servicios internos no se exponen directamente al cliente.
