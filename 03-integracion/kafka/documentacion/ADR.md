# ADR-001 — Comunicación por eventos con un log tipo Kafka

- **Estado:** Aceptado
- **Fecha:** 2026-07-06
- **Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)
- **Contexto del módulo:** `patterns-lab/03-integracion/kafka`

## Contexto

Acoplar servicios con llamadas síncronas los vuelve frágiles y difíciles de escalar. Se busca
una comunicación asíncrona, durable y con posibilidad de re-lectura.

## Decisión

Comunicarse por **eventos** en un **log append-only** (topic) al estilo Kafka: el productor
publica con una key; los consumidores leen a su ritmo llevando su propio offset y pueden releer.
La demo usa un broker en memoria; en producción, Apache Kafka + `spring-kafka`.

## Alternativas consideradas

1. **REST/gRPC síncrono** — para request/response; acopla temporalmente. Complementario.
2. **RabbitMQ** — colas con routing por exchange; mejor para work queues con routing fino.
3. **Pub/Sub gestionado** (SQS/SNS, Pub/Sub) — menos operación, menos control.

## Consecuencias

**Positivas**
- Desacople, escala, retención y replay de eventos.

**Negativas / riesgos**
- Operar/pagar un cluster; entrega at-least-once → idempotencia; consistencia eventual.

## Cumplimiento

- El topic es append-only; los consumidores committean offset.
- Los consumidores son idempotentes (at-least-once).
- En producción se usa spring-kafka; el modelo conceptual es el mismo.
