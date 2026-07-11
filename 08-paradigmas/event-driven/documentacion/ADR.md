# ADR-001 — Paradigma orientado a eventos con bus en proceso

- **Estado:** Aceptado
- **Fecha:** 2026-07-07
- **Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)
- **Contexto del módulo:** `patterns-lab/08-paradigmas/event-driven`

## Contexto

Cuando un hecho de negocio (se creó un pedido) dispara varias acciones (facturar, descontar stock,
notificar), llamarlas en secuencia desde el productor lo acopla a todas: agregar una acción obliga a
tocar el productor, y un fallo en una arrastra a las demás.

## Decisión

Adoptar el **paradigma orientado a eventos**: el productor **publica** un evento inmutable
(`OrderPlacedEvent`) en un **bus en proceso** (`ApplicationEventPublisher`) y los consumidores se
**suscriben** con `@EventListener`. El productor no conoce a los consumidores (**acoplamiento
débil**). Con `@Async` una reacción puede ser **asincrónica** sin frenar al productor.

## Alternativas consideradas

1. **Llamadas directas en secuencia** — simple, pero acopla al productor con cada consumidor.
2. **Broker externo (Kafka/RabbitMQ)** — eventos entre procesos/servicios; más infra (ver cat. 03).
3. **Observer manual** — el patrón clásico sin el soporte del contenedor.

## Consecuencias

**Positivas**
- Bajo acoplamiento: agregar un consumidor no toca al productor; reacciones síncronas o asíncronas.

**Negativas / riesgos**
- Flujo menos explícito (más difícil de seguir); orden/errores de listeners a gestionar; el bus en
  proceso no sobrevive a caídas (para durabilidad, broker + outbox).

## Cumplimiento

- El productor solo publica el hecho; nunca invoca a los consumidores directamente.
- Los eventos son inmutables y describen algo ocurrido (pasado).
- Reacciones asíncronas con `@Async` + `@EnableAsync`, tolerando su naturaleza no bloqueante.
