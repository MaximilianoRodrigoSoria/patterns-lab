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
  <img src="https://img.shields.io/badge/Patterns_Lab-04%C2%B7Persistencia-02ECB6?style=flat-square&labelColor=1A1C1F" alt="Categoría">
  <img src="https://img.shields.io/badge/Postman-Collection-06C69C?style=flat-square&logo=postman&logoColor=white&labelColor=1A1C1F" alt="Postman">
  <img src="https://img.shields.io/badge/Deck-8_páginas-06C69C?style=flat-square&logo=microsoftpowerpoint&logoColor=white&labelColor=1A1C1F" alt="Deck">
</p>

# Bloqueo Pesimista — `SELECT ... FOR UPDATE` para recursos disputados

> Módulo del *Software Architecture Lab*. Demuestra **un único concepto**: cómo serializar el
> acceso a una fila muy disputada bloqueándola en la base con `@Lock(PESSIMISTIC_WRITE)`, para
> que un recurso escaso (una butaca) no se venda dos veces.

**Categoría:** persistencia
**Stack:** Spring Boot 3 · Spring Data JPA · Hibernate · H2 (embebido) · Java 21 · Docker Compose
**Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)

---

## Conceptos clave

| Término | Significado |
|---|---|
| **Bloqueo pesimista** | Se asume que el conflicto es probable: se bloquea la fila **antes** de tocarla. |
| **`SELECT ... FOR UPDATE`** | Lee y bloquea la fila hasta el commit; otras transacciones esperan. |
| **`PESSIMISTIC_WRITE`** | Modo de lock de JPA que se traduce a `FOR UPDATE`. |
| **Serialización** | El acceso a la fila se ordena: una transacción a la vez. |

---

## 1. ¿Qué problema resuelve?

Cuando un recurso **escaso y muy disputado** (una butaca puntual, el último item de stock) puede
ser tomado por varios a la vez, hace falta que "verificar que está libre" y "marcarlo como
tomado" ocurran de forma **atómica y serializada**. El bloqueo pesimista lo logra bloqueando la
fila en la base (`SELECT ... FOR UPDATE`) al leerla: mientras la transacción no commitea, nadie
más puede leer-para-actualizar esa misma fila. Así la butaca **no se vende dos veces**, sin
depender de que los clientes reintenten (como sí hace el optimista).

## 2. ¿Cuándo utilizarlo?

- **Alta contención** sobre la misma fila (muchos compiten por el mismo recurso).
- Recursos **escasos** donde el doble uso es inaceptable (butacas, inventario crítico, cupos).
- Cuando **reintentar sale caro** o no es idempotente y preferís esperar el turno.
- Secciones críticas cortas donde bloquear un instante es aceptable.

## 3. ¿Cuándo NO utilizarlo?

- **Baja contención**: bloquear de más desperdicia paralelismo → usá optimista (`@Version`).
- Transacciones **largas**: mantener el lock mucho tiempo estrangula el sistema.
- Cuando el orden de adquisición de varios locks no está controlado (riesgo de **deadlock**).
- Sistemas distribuidos sin base única: el lock de fila no cubre varios nodos/servicios.

## 4. ¿Qué alternativas existen?

- **Bloqueo optimista** (`@Version`): no bloquea, detecta el choque al escribir (ver
  [`optimistic-lock`](../optimistic-lock)). Mejor con baja contención.
- **Single-writer / cola**: serializar las reservas por partición o actor (Kafka, un worker).
- **Restricción única + insert**: modelar la reserva como una fila con `UNIQUE(seat_id)`.
- **Locks distribuidos** (Redis/Zookeeper): cuando el recurso no vive en una sola base.

## 5. ¿Cómo funciona internamente?

```
Tx A: reserve(A1)   Tx B: reserve(A1)
  SELECT A1 FOR UPDATE  ──► fila A1 BLOQUEADA por A
                        SELECT A1 FOR UPDATE ──► B ESPERA (fila bloqueada)
  ¿libre? sí → reservar
  COMMIT  ──► libera el lock
                        B despierta → ¿libre? NO (ya reservada) → 409 seat_taken
```

El repositorio [`SeatRepository`](./backend/src/main/java/com/ar/laboratory/pessimisticlock/SeatRepository.java)
usa `@Lock(LockModeType.PESSIMISTIC_WRITE)` en `findByIdForUpdate`. El servicio
[`SeatService`](./backend/src/main/java/com/ar/laboratory/pessimisticlock/SeatService.java)
lee-con-lock, comprueba y reserva dentro de la misma transacción. Diagrama en
[`documentacion/Diagrama.mmd`](./documentacion/Diagrama.mmd).

## 6. Implementación paso a paso

1. **Entidad:** [`Seat`](./backend/src/main/java/com/ar/laboratory/pessimisticlock/Seat.java) con `reserved` y `reservedBy`.
2. **Lock en el repo:** método con `@Lock(PESSIMISTIC_WRITE)` → `SELECT ... FOR UPDATE`.
3. **Servicio:** `@Transactional` que lee-con-lock, chequea y marca reservada (todo atómico).
4. **Endpoint:** `POST /seats/{id}/reserve`; si ya estaba tomada → **409 Conflict**.
5. **Transacción corta:** liberar el lock cuanto antes; en prod, un timeout de adquisición.

## 7. Ejecución local con Docker Compose

```bash
cd patterns-lab/04-persistencia/pessimistic-lock
docker compose up --build      # API en :8080 (H2 embebido)

# 1) ver las butacas precargadas
curl localhost:8080/seats

# 2) reservar A1 (SELECT ... FOR UPDATE bloquea la fila mientras reserva)
curl -X POST localhost:8080/seats/A1/reserve -H 'Content-Type: application/json' \
     -d '{"customer":"Maxi"}'
#   -> {"id":"A1","section":"Platea","reserved":true,"reservedBy":"Maxi"}

# 3) intentar reservarla de nuevo -> 409 Conflict
curl -i -X POST localhost:8080/seats/A1/reserve -H 'Content-Type: application/json' \
     -d '{"customer":"Ana"}'
#   -> HTTP/1.1 409  {"error":"seat_taken",...}
```

## 8. Ventajas y desventajas

**Ventajas**
- Serializa el acceso: el recurso disputado no se toma dos veces, sin reintentos.
- Chequeo + escritura atómicos dentro de una transacción.
- Comportamiento predecible bajo alta contención.

**Desventajas**
- Reduce el paralelismo: las transacciones **esperan** el lock.
- Riesgo de **deadlocks** y de esperas largas si la transacción no es corta.
- Solo cubre una base de datos: no sirve como lock distribuido entre servicios.

## 9. Trade-offs

Se **gana** correctitud garantizada sobre la fila disputada (una a la vez) a costa de **resignar**
concurrencia: las demás transacciones esperan. Frente al **optimista**, el pesimista evita la
tormenta de reintentos cuando la contención es alta, pero paga con menor paralelismo y riesgo de
deadlock. Regla práctica: **optimista por defecto; pesimista cuando la fila es un recurso escaso
y muy disputado** donde reintentar sería peor que esperar.

## 10. Referencias

- Jakarta Persistence — *Pessimistic Locking* (`LockModeType`): https://jakarta.ee/specifications/persistence/
- Spring Data JPA — *@Lock*: https://docs.spring.io/spring-data/jpa/reference/jpa/locking.html
- PostgreSQL — *Explicit Locking / FOR UPDATE*: https://www.postgresql.org/docs/current/explicit-locking.html
- Martin Fowler — *Pessimistic Offline Lock*: https://martinfowler.com/eaaCatalog/pessimisticOfflineLock.html

---

## Estructura de esta carpeta

```text
pessimistic-lock/
├── README.md
├── docker-compose.yml
├── backend/
│   ├── build.gradle · Dockerfile · settings.gradle
│   └── src/main/java/com/ar/laboratory/pessimisticlock/
│       ├── PessimisticLockApplication.java
│       ├── Seat.java                    # entidad butaca
│       ├── SeatRepository.java          # @Lock(PESSIMISTIC_WRITE) -> SELECT ... FOR UPDATE
│       ├── SeatService.java             # lee-con-lock, chequea y reserva (atómico)
│       ├── SeatController.java          # POST /seats/{id}/reserve (409 si tomada)
│       ├── SeatAlreadyReservedException.java
│       └── DataSeeder.java              # precarga butacas de ejemplo
├── documentacion/  # PESSIMISTIC-LOCK.pptx · PESSIMISTIC-LOCK.pdf · ADR.md · Diagrama.mmd
└── extras/postman_collection.json
```


---

<!-- diagrama-mermaid -->
## 📊 Diagrama

```mermaid
%% Bloqueo pesimista: SELECT ... FOR UPDATE serializa el acceso a la butaca
%% Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256
%% LinkedIn: https://www.linkedin.com/in/soriamaximilianorodrigo/
flowchart TB
    T1[Tx A: reservar A1] -->|SELECT A1 FOR UPDATE| LOCK[(fila A1 bloqueada)]
    T2[Tx B: reservar A1] -->|SELECT A1 FOR UPDATE espera| LOCK
    LOCK --> CHK{A libre?}
    CHK -->|si| SET[A marca reservada y commitea]
    SET -->|libera el lock| T2
    T2 --> CHK2{B: sigue libre?}
    CHK2 -->|no, ya reservada| REJ[409 seat_taken]
    classDef c fill:#0F2A3F,stroke:#14B8A6,color:#fff;
    class LOCK,REJ c;
```


---

<!-- deck-preview -->
## 🎞️ Presentación

<p align="center">
  <a href="documentacion/PESSIMISTIC-LOCK.pdf">
    <img width="70%" src="documentacion/imagenes/deck-preview.png" alt="Deck (primera slide)">
  </a>
</p>

> Deck completo (8 páginas) en [`PESSIMISTIC-LOCK.pdf`](documentacion/PESSIMISTIC-LOCK.pdf).
