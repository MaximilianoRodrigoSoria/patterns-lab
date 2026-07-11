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

# Event Sourcing — los eventos son la fuente de verdad

> Módulo del *Software Architecture Lab*. Demuestra **un único concepto**: en vez de guardar
> el **estado actual** de una entidad, se guarda la **secuencia de eventos** que lo
> produjeron. El estado se reconstruye reproduciendo (replay) esos eventos.

**Categoría:** arquitectura
**Stack:** Spring Boot 3 · Java 21 (sealed + pattern matching) · Docker Compose (event store en memoria)
**Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)

> **Relación con [`cqrs`](../cqrs):** se combinan muy seguido. Los eventos de este módulo son
> exactamente lo que alimenta las proyecciones/read models de CQRS. Aquí se muestra event
> sourcing **solo**, para aislar el concepto.

---

## Conceptos clave

| Término | Significado |
|---|---|
| **Evento** | Un hecho que ya ocurrió, inmutable (AccountOpened, MoneyDeposited). |
| **Event store** | Log **append-only** de eventos; la única fuente de verdad. |
| **Replay** | Reconstruir el estado aplicando los eventos en orden. |
| **Aggregate** | La entidad (Account) cuyo estado se deriva de sus eventos. |
| **Time-travel** | Reconstruir el estado tal como estaba en una versión pasada. |

---

## 1. ¿Qué problema resuelve?

En el modelo tradicional guardamos el **estado actual** y, al actualizarlo, **perdemos** cómo
llegamos ahí. Si más tarde necesitamos auditar, depurar o entender la historia, esa
información ya no existe. Event sourcing invierte el enfoque: la fuente de verdad es el
**registro inmutable de todo lo que pasó**. El estado actual es solo una proyección que se
puede recalcular en cualquier momento; y como el log completo está guardado, se puede
auditar, reproducir y reconstruir el estado en cualquier punto del tiempo.

## 2. ¿Cuándo utilizarlo?

- Dominios donde la **historia importa**: finanzas, contabilidad, trazabilidad, legal.
- Requisitos fuertes de **auditoría** ("¿quién, qué, cuándo y en qué orden?").
- Cuando se necesita **reconstruir estados pasados** o depurar reproduciendo lo ocurrido.
- Combinado con **CQRS**: los eventos alimentan múltiples read models.

## 3. ¿Cuándo NO utilizarlo?

- CRUD simple donde solo importa el **estado actual**: agrega complejidad sin beneficio.
- Cuando no se toleran los desafíos de **versionado de eventos** (los esquemas evolucionan).
- Si el equipo no está preparado para el cambio de mentalidad (no se hace `UPDATE`/`DELETE`).
- Dominios sin valor en la historia y con altísimo volumen donde el replay sería caro
  (mitigable con **snapshots**, pero suma complejidad).

## 4. ¿Qué alternativas existen?

- **CRUD / estado mutable**: simple; suficiente cuando la historia no importa.
- **Tabla de auditoría / changelog**: guarda historia en paralelo, sin ser la fuente de verdad.
- **CDC (Change Data Capture)**: deriva un flujo de cambios desde una base tradicional.
- **Snapshots + eventos**: optimización del propio event sourcing para acortar el replay.

## 5. ¿Cómo funciona internamente?

```
COMANDO (depositar $500)
   │
   ▼
AccountService: replay de eventos → estado actual → valida la regla
   │  (si es válida)
   ▼
EventStore.append(MoneyDeposited)   ← append-only, nunca update/delete
   │
   ▼
CONSULTA de estado → Account.rebuild(events) → fold de los eventos → saldo
```

El estado nunca se guarda; se **deriva** con `Account.rebuild(events)`, que aplica cada
evento con un `switch` exhaustivo sobre la interfaz `sealed`. Diagrama en
[`documentacion/Diagrama.mmd`](./documentacion/Diagrama.mmd).

> **Time-travel:** como el log guarda cada versión, reconstruir el estado "hasta la versión N"
> es tan simple como reproducir los primeros N eventos (`GET /accounts/{id}?at=N`).

## 6. Implementación paso a paso

1. **Eventos** [`AccountEvent`](./backend/src/main/java/com/ar/laboratory/eventsourcing/events/AccountEvent.java)
   (`sealed`: AccountOpened, MoneyDeposited, MoneyWithdrawn) y su envoltorio persistido
   [`StoredEvent`](./backend/src/main/java/com/ar/laboratory/eventsourcing/events/StoredEvent.java) (secuencia + timestamp).
2. **Event store** [`EventStore`](./backend/src/main/java/com/ar/laboratory/eventsourcing/store/EventStore.java):
   append-only; `load` y `loadUpTo` (time-travel).
3. **Aggregate** [`Account`](./backend/src/main/java/com/ar/laboratory/eventsourcing/domain/Account.java):
   `rebuild(events)` + `apply(event)` (pattern matching).
4. **Casos de uso** [`AccountService`](./backend/src/main/java/com/ar/laboratory/eventsourcing/domain/AccountService.java):
   replay → validar → `append` del nuevo evento.
5. **API** [`AccountController`](./backend/src/main/java/com/ar/laboratory/eventsourcing/api/AccountController.java):
   comandos + estado (replay) + `/events` (el log) + `?at=N` (time-travel).

## 7. Ejecución local con Docker Compose

```bash
cd patterns-lab/01-arquitectura/event-sourcing
docker compose up --build      # API en :8080

# 1) abrir cuenta (devuelve id)
curl -X POST localhost:8080/api/v1/accounts -H 'Content-Type: application/json' -d '{"owner":"Maxi"}'
# 2) depositar $500 y extraer $200 (reemplazar {id})
curl -X POST localhost:8080/api/v1/accounts/{id}/deposit  -H 'Content-Type: application/json' -d '{"amountCents":50000}'
curl -X POST localhost:8080/api/v1/accounts/{id}/withdraw -H 'Content-Type: application/json' -d '{"amountCents":20000}'
# 3) estado actual (replay)  |  4) el log de eventos  |  5) time-travel a la versión 2
curl localhost:8080/api/v1/accounts/{id}
curl localhost:8080/api/v1/accounts/{id}/events
curl "localhost:8080/api/v1/accounts/{id}?at=2"
```

El log de eventos (fuente de verdad) se ve así:

```json
[
  { "sequence": 1, "type": "AccountOpened",  "event": { "accountId": "ACC-1a2b", "owner": "Maxi" } },
  { "sequence": 2, "type": "MoneyDeposited", "event": { "accountId": "ACC-1a2b", "amountCents": 50000 } },
  { "sequence": 3, "type": "MoneyWithdrawn", "event": { "accountId": "ACC-1a2b", "amountCents": 20000 } }
]
```

## 8. Ventajas y desventajas

**Ventajas**
- Auditoría total e inmutable: queda registrado *todo* lo que pasó, en orden.
- Se puede reconstruir el estado en cualquier punto del tiempo (debug, análisis).
- Fuente natural de eventos para CQRS, integraciones y analítica.
- Modelo de escritura simple: solo se **agrega** (nunca update/delete).

**Desventajas**
- Cambio de mentalidad y mayor complejidad conceptual.
- **Versionado de eventos**: el esquema evoluciona y hay que manejarlo.
- El replay puede ser costoso en aggregates con muchos eventos (→ snapshots).
- Consultas ad-hoc requieren proyecciones (no se consulta el log directamente).

## 9. Trade-offs

Se **gana** una historia completa, auditable y reproducible, y una fuente de eventos ideal
para CQRS. Se **resigna** simplicidad: no hay estado mutable directo, aparece el versionado
de eventos y el costo del replay. Conviene donde la **historia tiene valor de negocio**; en
CRUD simple, el costo supera al beneficio.

## 10. Referencias

- Martin Fowler — *Event Sourcing*: https://martinfowler.com/eaaDev/EventSourcing.html
- Chris Richardson — *Pattern: Event sourcing*: https://microservices.io/patterns/data/event-sourcing.html
- Microsoft — *Event Sourcing pattern*: https://learn.microsoft.com/azure/architecture/patterns/event-sourcing
- Greg Young — *CQRS and Event Sourcing* (charlas y documentos fundacionales).

---

## Estructura de esta carpeta

```text
event-sourcing/
├── README.md
├── docker-compose.yml
├── backend/
│   ├── build.gradle · Dockerfile · settings.gradle
│   └── src/main/java/com/ar/laboratory/eventsourcing/
│       ├── EventSourcingApplication.java
│       ├── api/      # AccountController + Dtos + ApiExceptionHandler
│       ├── events/   # AccountEvent (sealed) + StoredEvent
│       ├── store/    # EventStore (append-only)
│       └── domain/   # Account (replay), AccountView, AccountService
├── documentacion/
│   ├── EVENT-SOURCING.pptx
│   ├── ADR.md
│   └── Diagrama.mmd
└── extras/
    └── postman_collection.json
```


---

<!-- diagrama-mermaid -->
## 📊 Diagrama

```mermaid
%% Event Sourcing: comando -> validar por replay -> append; estado por replay; time-travel
%% Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256
%% LinkedIn: https://www.linkedin.com/in/soriamaximilianorodrigo/
sequenceDiagram
    autonumber
    participant Cliente
    participant Svc as AccountService
    participant ES as EventStore (append-only)

    Note over Cliente,ES: COMANDO (depositar)
    Cliente->>Svc: POST /accounts/{id}/deposit
    Svc->>ES: load(id)
    ES-->>Svc: eventos [AccountOpened, ...]
    Note over Svc: Account.rebuild(eventos) → estado actual<br/>valida la regla de negocio
    Svc->>ES: append(MoneyDeposited)   %% nunca update/delete
    Svc-->>Cliente: 202 Accepted

    Note over Cliente,ES: CONSULTA de estado (replay)
    Cliente->>Svc: GET /accounts/{id}
    Svc->>ES: load(id)
    ES-->>Svc: todos los eventos
    Note over Svc: fold de eventos → saldo, versión
    Svc-->>Cliente: 200 estado actual

    Note over Cliente,ES: TIME-TRAVEL
    Cliente->>Svc: GET /accounts/{id}?at=2
    Svc->>ES: loadUpTo(id, 2)
    ES-->>Svc: primeros 2 eventos
    Svc-->>Cliente: 200 estado en la versión 2
```


---

<!-- deck-preview -->
## 🎞️ Presentación

<p align="center">
  <a href="documentacion/EVENT-SOURCING.pdf">
    <img width="70%" src="documentacion/imagenes/deck-preview.png" alt="Deck (primera slide)">
  </a>
</p>

> Deck completo (8 páginas) en [`EVENT-SOURCING.pdf`](documentacion/EVENT-SOURCING.pdf).
