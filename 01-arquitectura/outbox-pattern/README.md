<!-- banner-badges -->
<p align="center">
  <a href="https://www.linkedin.com/in/soriamaximilianorodrigo/" target="_blank" rel="noopener noreferrer">
    <img width="100%" src="../../docs/img/banner.gif" alt="Maximiliano Rodrigo Soria">
  </a>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Spring_Boot-3.3.5-06C69C?style=flat-square&logo=springboot&logoColor=white&labelColor=1A1C1F" alt="Spring Boot">
  <img src="https://img.shields.io/badge/Java-21-06C69C?style=flat-square&logo=openjdk&logoColor=white&labelColor=1A1C1F" alt="Java 21">
  <img src="https://img.shields.io/badge/Docker-Compose-06C69C?style=flat-square&logo=docker&logoColor=white&labelColor=1A1C1F" alt="Docker">
  <img src="https://img.shields.io/badge/Patterns_Lab-01%C2%B7Arquitectura-02ECB6?style=flat-square&labelColor=1A1C1F" alt="Categoría">
  <img src="https://img.shields.io/badge/Postman-Collection-06C69C?style=flat-square&logo=postman&logoColor=white&labelColor=1A1C1F" alt="Postman">
  <img src="https://img.shields.io/badge/Deck-8_páginas-06C69C?style=flat-square&logo=microsoftpowerpoint&logoColor=white&labelColor=1A1C1F" alt="Deck">
</p>

# Transactional Outbox — publicar eventos de forma confiable

> Módulo del *Software Architecture Lab*. Demuestra **un único concepto**: cómo garantizar
> que "cambié el estado de negocio" y "publiqué el evento" ocurran **de forma atómica**,
> evitando el problema del *dual-write* — sin usar una transacción distribuida (2PC).

**Categoría:** arquitectura
**Stack:** Spring Boot 3 · Spring Data JPA · H2 (embebido) · `@Scheduled` · Java 21 · Docker Compose
**Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)

> **Relación con [`event-sourcing`](../event-sourcing) y [`saga`](../saga):** el outbox es el
> mecanismo que hace **confiable** la publicación de los eventos que usan event sourcing, CQRS
> y las sagas por coreografía. Aquí se muestra el outbox **solo**, para aislar el concepto.

---

## Conceptos clave

| Término | Significado |
|---|---|
| **Dual-write** | Escribir en dos sistemas (base + broker) sin atomicidad: si uno falla, quedan inconsistentes. |
| **Tabla outbox** | Tabla donde se guarda el evento a publicar, en la misma transacción que el negocio. |
| **Relay / message relay** | Proceso que lee el outbox y publica los eventos al broker. |
| **At-least-once** | El evento se entrega al menos una vez (puede repetirse → consumidores idempotentes). |

---

## 1. ¿Qué problema resuelve?

Cuando una operación necesita **guardar en la base** y **publicar un evento** al broker
(Kafka/RabbitMQ), hacerlo como dos pasos separados es frágil: si la base commitea pero el
broker falla (o al revés), el sistema queda inconsistente — hay un pedido sin su evento, o un
evento de un pedido que no existe. Es el problema del **dual-write**. El outbox lo resuelve
escribiendo el evento en una **tabla outbox dentro de la misma transacción** que el cambio de
negocio; luego un **relay** publica esos eventos al broker de forma asíncrona y confiable.

## 2. ¿Cuándo utilizarlo?

- Siempre que un servicio deba **persistir estado y publicar eventos** de forma consistente.
- Arquitecturas **event-driven** (Kafka, RabbitMQ) donde no se puede perder ni duplicar-sin-control un evento.
- Como base de **sagas por coreografía**, **CQRS** y **event sourcing** distribuidos.
- Cuando **2PC no es viable** (el broker no participa en la transacción de la base).

## 3. ¿Cuándo NO utilizarlo?

- Si el servicio **no publica eventos** (no hay dual-write que resolver).
- Cuando ya se usa **Change Data Capture** (Debezium lee el log de la base y publica solo).
- Sistemas donde una **entrega best-effort** es aceptable y la consistencia no es crítica.
- Si sumar una tabla + relay + reintentos no se justifica por el volumen o criticidad.

## 4. ¿Qué alternativas existen?

- **CDC (Debezium)**: en vez de un relay que lee la tabla outbox, un conector lee el
  *transaction log* de la base y publica; complementa muy bien al outbox (patrón *Outbox + CDC*).
- **2PC / XA** entre base y broker: atómico pero con bloqueos y mala escalabilidad; poco usado.
- **Listener to Publisher** confiando en `@TransactionalEventListener(AFTER_COMMIT)`: publica
  tras el commit, pero si el broker falla ahí, el evento se pierde (sin la durabilidad del outbox).

## 5. ¿Cómo funciona internamente?

```
POST /orders  ─┐
               │  @Transactional  (UNA transacción de base de datos)
               ├─ orders.save(order)            → tabla ORDERS
               └─ outbox.save(OrderCreated)     → tabla OUTBOX (published=false)
                        │  commit atómico: ambos o ninguno
                        ▼
  OutboxRelay  @Scheduled cada 1s:
     lee OUTBOX where published=false
     publica al broker  →  si OK: marca published=true
                           si el broker falla: NO marca → reintenta en el próximo ciclo
```

Piezas: [`OrderService`](./backend/src/main/java/com/ar/laboratory/outbox/app/OrderService.java)
(`@Transactional`: order + outbox), [`OutboxRelay`](./backend/src/main/java/com/ar/laboratory/outbox/outbox/OutboxRelay.java)
(`@Scheduled`), [`EventPublisher`](./backend/src/main/java/com/ar/laboratory/outbox/outbox/EventPublisher.java)
(broker simulado). Diagrama en [`documentacion/Diagrama.mmd`](./documentacion/Diagrama.mmd).

> **At-least-once + idempotencia:** como el relay reintenta ante fallos, un evento puede
> publicarse más de una vez. Los consumidores deben ser **idempotentes** (deduplicar por id).

## 6. Implementación paso a paso

1. **Entidades:** [`OrderEntity`](./backend/src/main/java/com/ar/laboratory/outbox/domain/OrderEntity.java)
   (negocio) y [`OutboxMessage`](./backend/src/main/java/com/ar/laboratory/outbox/outbox/OutboxMessage.java)
   (evento a publicar, con `published`).
2. **Escritura atómica:** `OrderService.createOrder(...)` con `@Transactional` guarda ambos.
3. **Relay:** `OutboxRelay` con `@Scheduled` publica los pendientes y los marca.
4. **Broker simulado:** `EventPublisher` (con un toggle para simular caídas y ver el reintento).
5. **Observación:** `GET /api/v1/outbox` y `GET /api/v1/published` para ver el flujo.

## 7. Ejecución local con Docker Compose

```bash
cd patterns-lab/01-arquitectura/outbox-pattern
docker compose up --build      # API en :8080 (H2 embebido)

# 1) crear pedido (guarda order + evento en outbox, misma tx)
curl -X POST localhost:8080/api/v1/orders -H 'Content-Type: application/json' \
     -d '{"customer":"Maxi","amountCents":150000}'
# 2) ver el outbox (published pasa a true cuando el relay publica, ~1s)
curl localhost:8080/api/v1/outbox
# 3) ver lo publicado por el relay
curl localhost:8080/api/v1/published

# demo de reintento (at-least-once):
curl -X POST "localhost:8080/api/v1/broker/down?value=true"     # cae el broker
curl -X POST localhost:8080/api/v1/orders -H 'Content-Type: application/json' -d '{"customer":"Ana","amountCents":90000}'
curl localhost:8080/api/v1/outbox                               # queda published=false
curl -X POST "localhost:8080/api/v1/broker/down?value=false"    # se recupera -> el relay reintenta y publica
```

## 8. Ventajas y desventajas

**Ventajas**
- Elimina el dual-write: negocio y evento se confirman juntos (atomicidad local).
- Publicación confiable at-least-once sin 2PC.
- Desacopla la publicación (asíncrona) de la operación de negocio.
- Fácil de auditar: la tabla outbox es el registro de lo que debía publicarse.

**Desventajas**
- Una tabla y un relay extra que mantener y monitorear.
- Entrega at-least-once → los consumidores deben ser **idempotentes**.
- Latencia de publicación (según el intervalo del relay), salvo que se use CDC.
- Hay que limpiar/archivar el outbox (crece con el tiempo).

## 9. Trade-offs

Se **gana** consistencia entre la base y el broker sin bloqueos distribuidos, y una entrega
confiable. Se **resigna** simplicidad (tabla + relay + limpieza) y entrega *exactly-once*: se
acepta at-least-once y se traslada la idempotencia a los consumidores. Frente a CDC, el outbox
es más explícito y portable; CDC evita el polling pero acopla al *transaction log* de la base.

## 10. Referencias

- Chris Richardson — *Pattern: Transactional outbox*: https://microservices.io/patterns/data/transactional-outbox.html
- Chris Richardson — *Pattern: Polling publisher / Transaction log tailing*: https://microservices.io/patterns/data/polling-publisher.html
- Debezium — *Outbox Event Router*: https://debezium.io/documentation/reference/stable/transformations/outbox-event-router.html
- Microsoft — *Publisher/Subscriber & reliable messaging* (Azure Architecture Center).

---

## Estructura de esta carpeta

```text
outbox-pattern/
├── README.md
├── docker-compose.yml
├── backend/
│   ├── build.gradle · Dockerfile · settings.gradle
│   └── src/main/java/com/ar/laboratory/outbox/
│       ├── OutboxApplication.java     (@EnableScheduling)
│       ├── api/       # OrderController, OutboxController, Dtos
│       ├── app/       # OrderService (@Transactional: order + outbox)
│       ├── domain/    # OrderEntity
│       ├── outbox/    # OutboxMessage, OutboxRelay (@Scheduled), EventPublisher
│       └── repo/      # OrderRepository, OutboxRepository
├── documentacion/
│   ├── OUTBOX.pptx
│   ├── ADR.md
│   └── Diagrama.mmd
└── extras/
    └── postman_collection.json
```


---

<!-- diagrama-mermaid -->
## 📊 Diagrama

```mermaid
%% Transactional Outbox: escritura atomica (order + outbox) y relay que publica
%% Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256
%% LinkedIn: https://www.linkedin.com/in/soriamaximilianorodrigo/
sequenceDiagram
    autonumber
    participant Cliente
    participant Svc as OrderService
    participant DB as Base (ORDERS + OUTBOX)
    participant Relay as OutboxRelay (@Scheduled)
    participant Broker as Broker (Kafka/Rabbit)
    participant Cons as Consumidor

    Note over Svc,DB: UNA transacción (atómica)
    Cliente->>Svc: POST /orders
    Svc->>DB: INSERT order + INSERT outbox(published=false)
    DB-->>Svc: commit (ambos o ninguno)
    Svc-->>Cliente: 202 { id }

    loop cada 1s
        Relay->>DB: SELECT outbox WHERE published=false
        DB-->>Relay: mensajes pendientes
        Relay->>Broker: publish(evento)
        alt broker OK
            Broker-->>Relay: ack
            Relay->>DB: UPDATE outbox SET published=true
            Broker->>Cons: entrega (at-least-once → idempotente)
        else broker caído
            Broker-->>Relay: error
            Note over Relay,DB: no se marca → se reintenta el próximo ciclo
        end
    end
```


---

<!-- deck-preview -->
## 🎞️ Presentación

<p align="center">
  <a href="documentacion/OUTBOX.pdf">
    <img width="70%" src="documentacion/imagenes/deck-preview.png" alt="Deck (primera slide)">
  </a>
</p>

> Deck completo (8 páginas) en [`OUTBOX.pdf`](documentacion/OUTBOX.pdf).
