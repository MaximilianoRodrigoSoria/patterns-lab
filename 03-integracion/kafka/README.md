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

# Kafka — el log distribuido de eventos

> Módulo del *Software Architecture Lab*. Demuestra **un único concepto**: la mensajería basada
> en un **log append-only** (topic) del que múltiples consumidores leen a su ritmo, cada uno con
> su propio **offset**. La demo usa un broker en memoria para enseñar los conceptos sin
> infraestructura externa.

**Categoría:** integración
**Stack:** Spring Boot 3 · Java 21 · Docker Compose (broker en memoria; conceptos de Kafka)
**Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)

> **Nota:** para no depender de un cluster, el broker es una simulación en memoria. En
> producción se usa Apache Kafka + `spring-kafka`; los conceptos (topic-log, offset, key,
> consumer group) son los mismos.

---

## Conceptos clave

| Término | Significado |
|---|---|
| **Topic** | Un log append-only de registros; no se borran al consumirse. |
| **Offset** | Posición de un registro en el log; cada consumidor lleva el suyo. |
| **Key** | Clave del registro; define la partición y el orden por clave. |
| **Consumer group** | Consumidores que se reparten las particiones y committean offset. |

---

## 1. ¿Qué problema resuelve?

Acoplar servicios con llamadas síncronas los vuelve frágiles: si uno cae, el otro falla. Kafka
propone comunicarse por **eventos** en un log durable: el productor publica y sigue; los
consumidores leen **cuando pueden**, a su ritmo, y pueden **releer** desde cualquier offset. Es
la base de arquitecturas event-driven, streaming y de la integración desacoplada a gran escala.

## 2. ¿Cuándo utilizarlo?

- Comunicación **asíncrona y desacoplada** entre servicios (event-driven).
- **Alto volumen** de eventos y necesidad de retención/re-lectura.
- **Streaming** y procesamiento en tiempo (near-real-time).
- Cuando varios consumidores necesitan el **mismo** flujo de eventos.

## 3. ¿Cuándo NO utilizarlo?

- Cuando se necesita una **respuesta inmediata** (request/response → REST/gRPC).
- Colas de trabajo simples con routing complejo (a veces RabbitMQ encaja mejor).
- Sistemas chicos donde operar un cluster de Kafka es sobredimensionado.

## 4. ¿Qué alternativas existen?

- **RabbitMQ** (colas, routing por exchange; ver el módulo `rabbitmq`).
- **AWS SQS/SNS**, **Google Pub/Sub**, **Azure Service Bus** (gestionados).
- **Redis Streams** / **NATS JetStream** para casos más livianos.
- **REST/gRPC** para lo síncrono.

## 5. ¿Cómo funciona internamente?

```
Productor ── publish(orders, key=ORD-1) ──►  TOPIC "orders" (log append-only)
                                              [off0][off1][off2]...
Consumidor ── poll(from=committedOffset) ──►  procesa off0, off1...  → commit offset
             (los eventos NO se borran; otro consumidor puede releer desde off0)
```

El [`Broker`](./backend/src/main/java/com/ar/laboratory/kafka/broker/Broker.java) es el log; el
[`OrderProducer`](./backend/src/main/java/com/ar/laboratory/kafka/OrderProducer.java) publica y el
[`OrderConsumer`](./backend/src/main/java/com/ar/laboratory/kafka/OrderConsumer.java) hace polling
y avanza su offset. Diagrama en [`documentacion/Diagrama.mmd`](./documentacion/Diagrama.mmd).

## 6. Implementación paso a paso

1. **Topic-log**: estructura append-only con offset por registro.
2. **Producer**: publica con una **key** (partición/orden).
3. **Consumer**: hace poll desde su offset committeado, procesa y avanza.
4. Exponer el log y el estado del consumidor para observarlo.
5. En producción: reemplazar por `spring-kafka` (`@KafkaListener`, `KafkaTemplate`).

## 7. Ejecución local con Docker Compose

```bash
cd patterns-lab/03-integracion/kafka
docker compose up --build      # API en :8080

curl -X POST "localhost:8080/orders?amount=1500"   # produce (devuelve offset)
curl -X POST "localhost:8080/orders?amount=900"
curl localhost:8080/topic       # el log con offsets
curl localhost:8080/consumed    # el consumidor procesó cada uno una vez
```

## 8. Ventajas y desventajas

**Ventajas**
- Desacople total productor/consumidor; comunicación asíncrona.
- Retención y **re-lectura** (replay) de eventos.
- Escala a alto volumen; múltiples consumidores del mismo flujo.
- Base de event sourcing, CQRS y streaming.

**Desventajas**
- Operar un cluster (o pagar uno gestionado) tiene su costo/complejidad.
- Entrega **at-least-once** → consumidores idempotentes.
- Consistencia eventual; no es request/response.

## 9. Trade-offs

Se **gana** desacople, escala y durabilidad de eventos. Se **resigna** inmediatez (es
asíncrono) y simplicidad operativa. Kafka brilla en event-driven y streaming; para trabajo con
routing fino, RabbitMQ puede encajar mejor; para respuesta inmediata, REST/gRPC.

## 10. Referencias

- Apache Kafka — *Introduction*: https://kafka.apache.org/intro
- Spring for Apache Kafka: https://docs.spring.io/spring-kafka/reference/
- Confluent — *Kafka concepts*: https://developer.confluent.io/
- Jay Kreps — *The Log*: https://engineering.linkedin.com/distributed-systems/log-what-every-software-engineer-should-know-about-real-time-datas-unifying

---

## Estructura de esta carpeta

```text
kafka/
├── README.md · docker-compose.yml
├── backend/src/main/java/com/ar/laboratory/kafka/
│   ├── KafkaApplication.java
│   ├── broker/Broker.java     # topic = log append-only (offset, key, value)
│   ├── OrderProducer.java     # publica al topic con key
│   ├── OrderConsumer.java     # polling + commit de offset
│   └── KafkaController.java   # /orders, /topic, /consumed
├── documentacion/  # KAFKA.pptx · ADR.md · Diagrama.mmd
└── extras/postman_collection.json
```


---

<!-- diagrama-mermaid -->
## 📊 Diagrama

```mermaid
%% Kafka: productor -> topic log append-only -> consumidores con su offset
%% Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256
%% LinkedIn: https://www.linkedin.com/in/soriamaximilianorodrigo/
flowchart LR
    P[Productor] -->|publish key=ORD-1| T
    subgraph T[Topic orders - log append-only]
      O0[off0] --> O1[off1] --> O2[off2]
    end
    T -->|poll desde committedOffset| C1[Consumidor A]
    T -->|puede releer desde off0| C2[Consumidor B]
    classDef t fill:#0F2A3F,stroke:#14B8A6,color:#fff;
    classDef c fill:#E6F5F1,stroke:#0D9488,color:#0F2A3F;
    class O0,O1,O2 t;
    class C1,C2 c;
```


---

<!-- deck-preview -->
## 🎞️ Presentación

<p align="center">
  <a href="documentacion/KAFKA.pdf">
    <img width="70%" src="documentacion/imagenes/deck-preview.png" alt="Deck (primera slide)">
  </a>
</p>

> Deck completo (8 páginas) en [`KAFKA.pdf`](documentacion/KAFKA.pdf).
