# ADR-001 — Exponer los microservicios detrás de un API Gateway

- **Estado:** Aceptado
- **Fecha:** 2026-07-06
- **Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)
- **Contexto del módulo:** `patterns-lab/01-arquitectura/api-gateway`

## Contexto

Con varios microservicios, exponerlos directamente obliga a los clientes a conocer la
topología interna y a cada servicio a re-implementar auth, CORS, rate limiting y logging.

## Decisión

Colocar un **API Gateway** como único punto de entrada: enruta cada request al servicio
correcto (tabla de rutas) y aplica las **preocupaciones de borde** una sola vez (aquí,
autenticación por API key en un filtro). Los servicios quedan internos, no expuestos.

## Alternativas consideradas

1. **Cliente llama directo a cada servicio** — acopla el cliente a la topología; descartado.
2. **Gateway gestionado** (Spring Cloud Gateway, Kong, NGINX, Envoy) — la opción de producción;
   la demo implementa un gateway mínimo para mostrar la mecánica.
3. **Service mesh** — mueve preocupaciones al sidecar; complementario, más complejo de operar.

## Consecuencias

**Positivas**
- Entrada única; clientes desacoplados de la topología interna.
- Auth/CORS/rate limiting/logging centralizados.
- Servicios internos ocultos y más simples.

**Negativas / riesgos**
- Salto de red extra (latencia) y un componente crítico a operar (HA necesaria).
- Riesgo de "god gateway" si se le agrega lógica de negocio.

## Cumplimiento

- El `ApiKeyFilter` corta en el borde antes de tocar los servicios.
- El enrutamiento vive en `RouteTable`; el gateway se mantiene fino (sin lógica de negocio).
- En producción se reemplaza por un gateway gestionado y los servicios se despliegan aparte.
