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
  <img src="https://img.shields.io/badge/Patterns_Lab-08%C2%B7Paradigmas-02ECB6?style=flat-square&labelColor=1A1C1F" alt="Categoría">
  <img src="https://img.shields.io/badge/Postman-Collection-06C69C?style=flat-square&logo=postman&logoColor=white&labelColor=1A1C1F" alt="Postman">
  <img src="https://img.shields.io/badge/Deck-8_páginas-06C69C?style=flat-square&logo=microsoftpowerpoint&logoColor=white&labelColor=1A1C1F" alt="Deck">
</p>

# Event-driven — programación orientada a eventos (bus en proceso)

> Módulo del *Software Architecture Lab*, categoría **08 · Paradigmas de Programación**. Demuestra
> **un único paradigma**: un **productor** publica un evento y varios **consumidores** desacoplados
> reaccionan, usando el bus embebido de Spring (`ApplicationEventPublisher` + `@EventListener`).

**Categoría:** paradigmas
**Stack:** Spring Boot 3.3.5 · Java 21 · Spring Events (`@EventListener`, `@Async`) · Docker Compose
**Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)

---

## Conceptos clave

| Término | Significado |
|---|---|
| **Evento** | Hecho ocurrido, inmutable, en pasado (`OrderPlacedEvent`). |
| **Productor** | Publica el evento; no sabe quién reacciona. |
| **Consumidor / listener** | Se suscribe con `@EventListener` y reacciona. |
| **Síncrono vs `@Async`** | Reacción en el hilo del productor, o en otro pool sin frenarlo. |

---

## 1. ¿Qué problema resuelve?

Un hecho de negocio (se creó un pedido) suele disparar **varias acciones**: facturar, descontar
stock, notificar. Si el productor las **llama en secuencia**, queda acoplado a todas: sumar una
acción obliga a **modificar el productor**, y un fallo arrastra al resto. El paradigma orientado a
eventos invierte esto: el productor solo **anuncia el hecho** y quien esté interesado **reacciona**.

## 2. ¿Cuándo utilizarlo?

- Un hecho dispara **múltiples efectos** independientes entre sí.
- Querés **agregar/quitar reacciones** sin tocar el productor (extensibilidad).
- Partes del proceso pueden ser **asincrónicas** (notificar, auditar).
- Como paso previo a eventos **entre servicios** (Kafka/RabbitMQ).

## 3. ¿Cuándo NO utilizarlo?

- Flujo **lineal y simple**: una llamada directa es más clara.
- Necesitás una **respuesta inmediata** que dependa del resultado de todos los efectos.
- Requerís **durabilidad/entrega garantizada**: el bus en proceso no sobrevive a caídas.

## 4. ¿Qué alternativas existen?

- **Llamadas directas** en secuencia (acoplado, pero explícito).
- **Broker externo** Kafka/RabbitMQ para eventos entre procesos (categoría 03 · integración).
- **Outbox pattern** para publicar eventos de forma confiable desde una transacción.
- **Patrón Observer** clásico, hecho a mano.

## 5. ¿Cómo funciona internamente?

```
POST /orders ──publishEvent──► [ Bus (ApplicationEventPublisher) ]
                                   │  OrderPlacedEvent
              ┌────────────────────┼─────────────────────┐
              ▼                    ▼                     ▼
        facturacion(sync)     stock(sync)        notificacion(@Async, otro hilo)
              └──────────────► EventLog ◄──────────────────┘
```

El [`OrderController`](./backend/src/main/java/com/ar/laboratory/eventdriven/OrderController.java)
publica el evento; los tres métodos de
[`OrderListeners`](./backend/src/main/java/com/ar/laboratory/eventdriven/OrderListeners.java) lo
reciben. La notificación lleva `@Async` (pool aparte). Diagrama en
[`documentacion/Diagrama.mmd`](./documentacion/Diagrama.mmd).

## 6. Implementación paso a paso

1. Definir el **evento** como un `record` inmutable (`OrderPlacedEvent`).
2. En el productor, inyectar **`ApplicationEventPublisher`** y `publishEvent(...)`.
3. Crear consumidores con métodos **`@EventListener`** (uno por reacción).
4. Marcar con **`@Async`** los que deban correr fuera del hilo del productor.
5. Habilitar async con **`@EnableAsync`** (`AsyncConfig`).
6. Observar el efecto en `GET /events-log`.

## 7. Ejecución local con Docker Compose

```bash
cd patterns-lab/08-paradigmas/event-driven
docker compose up --build      # API en :8080

# Publica el evento (el productor no llama a los consumidores)
curl -X POST localhost:8080/orders \
  -H "Content-Type: application/json" \
  -d '{"customer":"Maxi","amountCents":15000}'

# Muestra qué consumidores reaccionaron (facturación, stock, notificación async)
curl localhost:8080/events-log
```

## 8. Ventajas y desventajas

**Ventajas**
- **Bajo acoplamiento**: el productor no conoce a los consumidores.
- **Extensible**: sumar una reacción no toca al productor.
- Reacciones **síncronas o asíncronas** (`@Async`).
- Base conceptual de la arquitectura de **eventos** entre servicios.

**Desventajas**
- Flujo **menos explícito**: cuesta seguir "qué pasa cuando".
- **Orden y errores** de los listeners hay que gestionarlos.
- El bus en proceso **no es durable** (no sobrevive a caídas).

## 9. Trade-offs

Se **gana** desacoplamiento y extensibilidad; se **resigna** trazabilidad y control del flujo. Regla
práctica: eventos cuando un hecho tiene **múltiples efectos independientes**; llamada directa cuando
el flujo es lineal y necesitás el resultado. Para eventos **entre servicios** y durabilidad, broker
externo + outbox.

## 10. Referencias

- Spring — *Application Events*: https://docs.spring.io/spring-framework/reference/core/beans/context-introduction.html#context-functionality-events
- `@EventListener` / `@Async`: https://docs.spring.io/spring-framework/reference/integration/scheduling.html
- Martin Fowler — *What do you mean by "Event-Driven"?*: https://martinfowler.com/articles/201701-event-driven.html
- Enterprise Integration Patterns — *Publish-Subscribe*: https://www.enterpriseintegrationpatterns.com/patterns/messaging/PublishSubscribeChannel.html

---

## Estructura de esta carpeta

```text
event-driven/
├── README.md · docker-compose.yml
├── backend/
│   └── src/main/java/com/ar/laboratory/eventdriven/
│       ├── EventDrivenApplication.java
│       ├── OrderPlacedEvent.java     # el evento (hecho ocurrido)
│       ├── OrderController.java      # productor: POST /orders, GET /events-log
│       ├── OrderListeners.java       # 3 consumidores desacoplados (@EventListener)
│       ├── AsyncConfig.java          # @EnableAsync
│       └── EventLog.java             # traza de lo que reaccionó
├── documentacion/  # EVENT-DRIVEN.pptx · ADR.md · Diagrama.mmd
└── extras/postman_collection.json
```


---

<!-- diagrama-mermaid -->
## 📊 Diagrama

```mermaid
%% Event-driven: un productor publica un evento y varios consumidores desacoplados reaccionan
%% Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256
%% LinkedIn: https://www.linkedin.com/in/soriamaximilianorodrigo/
flowchart LR
    API[POST /orders - productor] -->|publishEvent| BUS[Bus de eventos - ApplicationEventPublisher]
    BUS -->|OrderPlacedEvent| L1[Facturacion - sincrono]
    BUS -->|OrderPlacedEvent| L2[Stock - sincrono]
    BUS -->|OrderPlacedEvent| L3[Notificacion - async]
    L1 --> LOG[EventLog]
    L2 --> LOG
    L3 --> LOG
    classDef c fill:#0F2A3F,stroke:#14B8A6,color:#fff;
    class API,BUS c;
```


---

<!-- deck-preview -->
## 🎞️ Presentación

<p align="center">
  <a href="documentacion/EVENT-DRIVEN.pdf">
    <img width="70%" src="documentacion/imagenes/deck-preview.png" alt="Deck (primera slide)">
  </a>
</p>

> Deck completo (8 páginas) en [`EVENT-DRIVEN.pdf`](documentacion/EVENT-DRIVEN.pdf).
