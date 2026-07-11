# ADR-001 — Publicar eventos con Transactional Outbox (en vez de dual-write o 2PC)

- **Estado:** Aceptado
- **Fecha:** 2026-07-06
- **Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)
- **Contexto del módulo:** `patterns-lab/01-arquitectura/outbox-pattern`

## Contexto

Al crear un pedido hay que persistir el estado y publicar un evento `OrderCreated` al broker.
Hacer los dos writes por separado (base y broker) genera el problema del **dual-write**: si
uno falla, quedan inconsistentes (pedido sin evento, o evento sin pedido). El broker no puede
participar en la transacción de la base, así que 2PC no es una opción razonable.

## Decisión

Usar el patrón **Transactional Outbox**: el evento se inserta en una **tabla outbox dentro de
la misma transacción** que el cambio de negocio (atomicidad local garantizada por la base).
Un **relay** (`@Scheduled`) lee los mensajes no publicados, los envía al broker y los marca
como publicados; ante un fallo del broker, no los marca y **reintenta** en el próximo ciclo,
logrando entrega **at-least-once**.

## Alternativas consideradas

1. **Dual-write directo** (guardar y publicar por separado) — descartado: no es atómico.
2. **2PC / XA** entre base y broker — bloqueos, mala escalabilidad, soporte limitado del broker.
3. **CDC (Debezium)** — excelente y complementario (lee el transaction log en vez de hacer
   polling); se deja documentado como evolución. Requiere infraestructura adicional.
4. **`@TransactionalEventListener(AFTER_COMMIT)`** — publica tras commit, pero sin durabilidad:
   si el broker falla ahí, el evento se pierde.

## Consecuencias

**Positivas**
- Consistencia entre base y broker sin 2PC; publicación confiable.
- Desacople de la publicación (asíncrona) respecto de la operación de negocio.
- La tabla outbox es un registro auditable de lo que debía publicarse.

**Negativas / riesgos**
- Tabla + relay + limpieza a mantener y monitorear.
- Entrega at-least-once → los consumidores deben ser **idempotentes**.
- Latencia según el intervalo del relay (mitigable con CDC).

## Cumplimiento

- `OrderService.createOrder` es `@Transactional` y guarda order + outbox juntos.
- `OutboxRelay` solo marca `published=true` tras un publish exitoso; ante error corta y reintenta.
- La demo usa H2 embebido y un broker simulado; en producción sería PostgreSQL + Kafka (o CDC).
