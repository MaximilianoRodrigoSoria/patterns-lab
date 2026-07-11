# ADR-001 — Enrutar mensajes con RabbitMQ (exchange/binding/queue)

- **Estado:** Aceptado
- **Fecha:** 2026-07-06
- **Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)
- **Contexto del módulo:** `patterns-lab/03-integracion/rabbitmq`

## Contexto

Hay que desacoplar productores y consumidores y, además, enrutar cada mensaje a los
destinatarios correctos con reglas flexibles, con semántica de colas (ack, reintentos, DLQ).

## Decisión

Usar **RabbitMQ** (smart broker AMQP): el productor publica a un **exchange** con una **routing
key**; el broker copia a las **queues** según los **bindings**. El consumidor hace ack y el
mensaje se retira. La demo simula el broker; en producción, `spring-amqp`.

## Alternativas consideradas

1. **Kafka** — log con retención/replay; mejor para streaming, no para work queues con ruteo fino.
2. **Pub/Sub gestionado** — menos operación, menos control del ruteo.
3. **Llamadas síncronas** — acoplan; no aplican para trabajo asíncrono.

## Consecuencias

**Positivas**
- Ruteo flexible; work queues; acks/TTL/dead-letter.

**Negativas / riesgos**
- Sin replay del stream; menor throughput que Kafka; operar el broker.

## Cumplimiento

- La topología (queues/bindings) se declara explícitamente.
- Consumir hace ack (dequeue); mensajes no re-leíbles.
- Para streaming/replay se usa Kafka (otro módulo).
