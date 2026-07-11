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
  <img src="https://img.shields.io/badge/Patterns_Lab-03%C2%B7Integración-02ECB6?style=flat-square&labelColor=1A1C1F" alt="Categoría">
  <img src="https://img.shields.io/badge/Postman-Collection-06C69C?style=flat-square&logo=postman&logoColor=white&labelColor=1A1C1F" alt="Postman">
  <img src="https://img.shields.io/badge/Deck-8_páginas-06C69C?style=flat-square&logo=microsoftpowerpoint&logoColor=white&labelColor=1A1C1F" alt="Deck">
</p>

# RabbitMQ — enrutar mensajes a colas

> Módulo del *Software Architecture Lab*. Demuestra **un único concepto**: un **broker
> inteligente** que enruta cada mensaje desde un **exchange** hacia una o varias **queues**
> según sus **bindings** y la **routing key**. A diferencia de Kafka, el mensaje se **retira** de
> la cola al consumirse.

**Categoría:** integración
**Stack:** Spring Boot 3 · Java 21 · Docker Compose (broker en memoria; conceptos de RabbitMQ)
**Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)

> **Nota:** broker simulado en memoria. En producción, RabbitMQ + `spring-amqp` (`@RabbitListener`,
> `RabbitTemplate`). Los conceptos (exchange, binding, routing key, queue, ack) son los mismos.

---

## Conceptos clave

| Término | Significado |
|---|---|
| **Exchange** | Recibe los mensajes del productor y decide a qué colas van. |
| **Binding** | Regla que conecta una routing key con una queue. |
| **Routing key** | Etiqueta del mensaje que el exchange usa para enrutar. |
| **Queue** | Buffer FIFO del que consume un consumidor; el mensaje se retira al hacer ack. |

---

## 1. ¿Qué problema resuelve?

Necesitás **desacoplar** productores y consumidores y, además, **enrutar** cada mensaje a los
destinatarios correctos con reglas flexibles (por tipo, prioridad, tópico). RabbitMQ es un
*smart broker*: el productor publica a un exchange con una routing key y el broker se encarga de
copiar el mensaje a las colas que correspondan. Cada consumidor procesa su cola y **confirma**
(ack); el mensaje se elimina. Ideal para *work queues* y ruteo fino.

## 2. ¿Cuándo utilizarlo?

- **Work queues**: repartir tareas entre workers (competing consumers).
- **Ruteo flexible**: direct, topic, fanout, headers.
- Cuando el mensaje se **procesa una vez** y se descarta (no hace falta re-leer).
- Necesidad de **acks, prioridades, TTL, dead-letter** listos de fábrica.

## 3. ¿Cuándo NO utilizarlo?

- Cuando hace falta **retención y replay** del stream (mejor Kafka).
- Volumen **altísimo** de streaming continuo (Kafka escala mejor ahí).
- Respuesta **inmediata** request/response (REST/gRPC).

## 4. ¿Qué alternativas existen?

- **Kafka** (log durable, replay; ver el módulo `kafka`).
- **AWS SQS/SNS**, **Google Pub/Sub**, **Azure Service Bus** (gestionados).
- **Redis** (listas/streams) para casos livianos.
- **ActiveMQ Artemis** u otros brokers AMQP/JMS.

## 5. ¿Cómo funciona internamente?

```
Productor ── publish(exchange, routingKey="order.created") ──► EXCHANGE
                                                                 │ bindings
                          order.created → [billing] [notifications]
                          order.cancelled → [notifications]
   billing:        [ORD-1]         ── consume (ack) → se retira
   notifications:  [ORD-1][ORD-2]  ── consume (ack) → se retira (FIFO)
```

El [`RabbitBroker`](./backend/src/main/java/com/ar/laboratory/rabbitmq/broker/RabbitBroker.java)
enruta por binding; la [`Topology`](./backend/src/main/java/com/ar/laboratory/rabbitmq/broker/Topology.java)
declara queues y bindings. Diagrama en [`documentacion/Diagrama.mmd`](./documentacion/Diagrama.mmd).

## 6. Implementación paso a paso

1. Declarar **queues** y sus **bindings** a routing keys (la topología).
2. **Publicar** al exchange con una routing key.
3. El exchange **copia** a cada queue bindeada.
4. **Consumir** (dequeue + ack) retira el mensaje.
5. En producción: `spring-amqp` con `@RabbitListener` y `RabbitTemplate`.

## 7. Ejecución local con Docker Compose

```bash
cd patterns-lab/03-integracion/rabbitmq
docker compose up --build      # API en :8080

curl -X POST "localhost:8080/publish?routingKey=order.created&msg=ORD-1"    # billing + notifications
curl -X POST "localhost:8080/publish?routingKey=order.cancelled&msg=ORD-1"  # solo notifications
curl localhost:8080/queues                  # contenido de cada cola
curl -X POST localhost:8080/consume/billing # saca un mensaje (se retira)
```

## 8. Ventajas y desventajas

**Ventajas**
- Ruteo flexible (direct, topic, fanout, headers).
- Work queues con competing consumers; acks, TTL, dead-letter.
- Desacople productor/consumidor.

**Desventajas**
- No retiene el stream para replay (el mensaje se va al consumirse).
- Menos throughput que Kafka en streaming masivo.
- Operar el broker (o pagar uno gestionado).

## 9. Trade-offs

Se **gana** ruteo fino y semántica de colas (acks, prioridades, DLQ). Se **resigna** la
retención/replay y el throughput extremo de Kafka. Regla práctica: RabbitMQ para *work queues* y
ruteo; Kafka para *event streaming* y re-lectura.

## 10. Referencias

- RabbitMQ — *Tutorials / Concepts*: https://www.rabbitmq.com/tutorials
- Spring AMQP: https://docs.spring.io/spring-amqp/reference/
- *AMQP 0-9-1 model explained*: https://www.rabbitmq.com/tutorials/amqp-concepts
- RabbitMQ vs Kafka (Confluent/RabbitMQ blogs).

---

## Estructura de esta carpeta

```text
rabbitmq/
├── README.md · docker-compose.yml
├── backend/src/main/java/com/ar/laboratory/rabbitmq/
│   ├── RabbitmqApplication.java
│   ├── broker/RabbitBroker.java  # exchange + bindings + queues (dequeue al consumir)
│   ├── broker/Topology.java      # declara queues y bindings
│   └── RabbitController.java     # /publish, /queues, /consume/{queue}
├── documentacion/  # RABBITMQ.pptx · ADR.md · Diagrama.mmd
└── extras/postman_collection.json
```


---

<!-- diagrama-mermaid -->
## 📊 Diagrama

```mermaid
%% RabbitMQ: exchange enruta por routing key a las queues bindeadas
%% Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256
%% LinkedIn: https://www.linkedin.com/in/soriamaximilianorodrigo/
flowchart LR
    P[Productor] -->|routingKey=order.created| X{{Exchange}}
    X -->|binding order.created| B[queue billing]
    X -->|binding order.created| N[queue notifications]
    X -->|binding order.cancelled| N
    B -->|consume + ack| CB[Consumidor billing]
    N -->|consume + ack| CN[Consumidor notifications]
    classDef x fill:#0F2A3F,stroke:#14B8A6,color:#fff;
    classDef q fill:#E6F5F1,stroke:#0D9488,color:#0F2A3F;
    class X x;
    class B,N q;
```


---

<!-- deck-preview -->
## 🎞️ Presentación

<p align="center">
  <a href="documentacion/RABBITMQ.pdf">
    <img width="70%" src="documentacion/imagenes/deck-preview.png" alt="Deck (primera slide)">
  </a>
</p>

> Deck completo (8 páginas) en [`RABBITMQ.pdf`](documentacion/RABBITMQ.pdf).
