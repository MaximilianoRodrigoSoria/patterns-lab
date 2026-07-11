# ADR-001 — Notificar eventos con Webhooks firmados (HMAC)

- **Estado:** Aceptado
- **Fecha:** 2026-07-06
- **Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)
- **Contexto del módulo:** `patterns-lab/03-integracion/webhooks`

## Contexto

Sistemas de terceros (o nuestros clientes) necesitan enterarse de eventos sin hacer polling. Y
como el endpoint receptor es público, hay que poder verificar que el llamado es auténtico.

## Decisión

Usar **webhooks**: el emisor hace un **POST** al endpoint del receptor al ocurrir el evento,
**firmando** el payload con **HMAC-SHA256** y enviando la firma en `X-Signature`. El receptor
recomputa la firma y la compara en **tiempo constante**; acepta (2xx) o rechaza (401). Reintentos
con backoff; el receptor es idempotente (dedupe por id) y valida timestamp (anti-replay).

## Alternativas consideradas

1. **Polling** — simple pero con retraso y costo; descartado para tiempo real.
2. **WebSocket/SSE** — para streams al cliente; distinto caso.
3. **Broker interno** (Kafka/colas) — para integración interna, no cross-boundary.

## Consecuencias

**Positivas**
- Notificación inmediata; interoperable; firma barata y efectiva.

**Negativas / riesgos**
- Endpoint público que proteger; at-least-once → idempotencia; manejar reintentos/anti-replay.

## Cumplimiento

- Se firma con HMAC y se compara en tiempo constante.
- El receptor deduplica por id y valida timestamp.
- El emisor reintenta con backoff ante respuestas no-2xx.
