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

# Debezium — CDC listo para producción

> Módulo del *Software Architecture Lab*. Demuestra **un único concepto**: cómo un conector
> **Debezium** lee el log de la base y emite eventos de cambio con un **envelope** estándar
> (`op`, `before`, `after`, `source`) hacia Kafka — CDC sin escribir un capturador a mano.

**Categoría:** integración
**Stack:** Spring Boot 3 · Java 21 · Docker Compose (conector CDC simulado)
**Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)

> **Relación con [`cdc`](../cdc):** CDC es el **concepto**; Debezium es la **herramienta** más
> usada para implementarlo. Con [`outbox-pattern`](../../01-arquitectura/outbox-pattern), el
> *Outbox Event Router* de Debezium publica los eventos del outbox sin polling.

---

## Conceptos clave

| Término | Significado |
|---|---|
| **Debezium** | Plataforma de CDC (conectores sobre Kafka Connect) para varias bases. |
| **Envelope** | Formato del evento: `{op, before, after, source, ts_ms}`. |
| **op** | Código de operación: `c` (create), `u` (update), `d` (delete), `r` (read/snapshot). |
| **Outbox Event Router** | SMT que enruta filas de la tabla outbox a topics por tipo de agregado. |

---

## 1. ¿Qué problema resuelve?

Implementar CDC a mano (leer el WAL/binlog, manejar offsets, snapshots, reconexión, formatos por
motor) es complejo y frágil. **Debezium** lo resuelve como un producto: conectores para
PostgreSQL, MySQL, MongoDB, SQL Server, Oracle, etc., que leen el log, hacen snapshot inicial y
producen eventos con un **envelope uniforme** a Kafka, con tolerancia a fallos y exactly-once
(con Kafka Connect). Vos solo consumís los eventos.

## 2. ¿Cuándo utilizarlo?

- **CDC en producción** sin escribir el capturador.
- Replicar a **search / cache / warehouse / otro servicio** en near-real-time.
- **Outbox + Debezium**: publicar eventos del outbox al broker sin polling.
- Migraciones/sincronización entre bases (strangler, dual-write seguro).

## 3. ¿Cuándo NO utilizarlo?

- Sistemas chicos donde montar Kafka Connect + Debezium es sobredimensionado.
- Cuando la app ya publica **eventos de dominio** ricos y suficientes.
- Motores/entornos donde no se puede habilitar el log lógico (permisos).

## 4. ¿Qué alternativas existen?

- **CDC casero** leyendo el log (más control, más trabajo; ver módulo `cdc`).
- **Polling** por timestamp/versión (pierde intermedios).
- **Servicios gestionados** (AWS DMS, Google Datastream, Striim).
- **Triggers + tabla de auditoría** (invasivo).

## 5. ¿Cómo funciona internamente?

```
Base (WAL/binlog) ──► Debezium connector (Kafka Connect)
                        ├─ snapshot inicial (op "r")
                        └─ stream de cambios: op c/u/d con before/after y source
                       ──► topic Kafka por tabla (ej. dbserver.public.products)
```

La demo simula la base ([`SourceDb`](./backend/src/main/java/com/ar/laboratory/debezium/SourceDb.java))
y el conector ([`DebeziumConnector`](./backend/src/main/java/com/ar/laboratory/debezium/DebeziumConnector.java))
que mapea INSERT/UPDATE/DELETE a `c`/`u`/`d`. Diagrama en [`documentacion/Diagrama.mmd`](./documentacion/Diagrama.mmd).

## 6. Implementación paso a paso

1. Habilitar el **log lógico** en la base (wal_level=logical en Postgres, binlog en MySQL).
2. Desplegar **Kafka Connect** con el conector Debezium de tu motor.
3. Configurar el conector (base, tablas, topics, transforms).
4. Consumir los eventos del topic (con el envelope `op/before/after`).
5. (Opcional) Activar el **Outbox Event Router** para publicar el outbox.

## 7. Ejecución local con Docker Compose

```bash
cd patterns-lab/03-integracion/debezium
docker compose up --build      # API en :8080

curl -X POST "localhost:8080/products/P1?name=Teclado&price=1500"   # op "c"
curl -X PUT  "localhost:8080/products/P1?name=Teclado&price=1300"   # op "u" (before + after)
curl -X DELETE localhost:8080/products/P1                            # op "d" (after null)
curl localhost:8080/debezium/events                                  # eventos con envelope
```

## 8. Ventajas y desventajas

**Ventajas**
- CDC de producción sin escribir el capturador.
- Envelope uniforme; conectores para muchos motores.
- Tolerante a fallos, snapshots, offsets y reconexión resueltos.
- Integra con Kafka y el ecosistema de streaming.

**Desventajas**
- Requiere **Kafka Connect** + operación del conector.
- Acopla al esquema físico; los cambios de esquema hay que manejarlos.
- Configuración inicial no trivial (permisos de log, transforms).

## 9. Trade-offs

Se **gana** un CDC robusto y estándar sin reinventar la rueda. Se **resigna** simplicidad
operativa (Kafka Connect, conectores) y el acople al modelo físico. Para publicar eventos con
semántica de dominio, se combina con el patrón **Outbox** (Debezium lo enruta).

## 10. Referencias

- Debezium — *Documentation*: https://debezium.io/documentation/
- Debezium — *Event flattening / Outbox Event Router*: https://debezium.io/documentation/reference/stable/transformations/outbox-event-router.html
- Confluent — *Kafka Connect + Debezium*.
- Gunnar Morling — charlas sobre Debezium/CDC.

---

## Estructura de esta carpeta

```text
debezium/
├── README.md · docker-compose.yml
├── backend/src/main/java/com/ar/laboratory/debezium/
│   ├── DebeziumApplication.java
│   ├── SourceDb.java           # base simulada con before/after en el log
│   ├── DebeziumConnector.java  # mapea a envelope op c/u/d + source
│   └── DebeziumController.java # /products (CRUD), /debezium/events
├── documentacion/  # DEBEZIUM.pptx · ADR.md · Diagrama.mmd
└── extras/postman_collection.json
```


---

<!-- diagrama-mermaid -->
## 📊 Diagrama

```mermaid
%% Debezium: conector CDC que lee el log y produce eventos con envelope a Kafka
%% Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256
%% LinkedIn: https://www.linkedin.com/in/soriamaximilianorodrigo/
flowchart LR
    DB[(Base - WAL/binlog)] --> DZ[Debezium connector - Kafka Connect]
    DZ -->|snapshot op r| T[[Topic Kafka]]
    DZ -->|stream op c/u/d + before/after| T
    T --> C1[Consumidor: search]
    T --> C2[Consumidor: warehouse]
    classDef db fill:#0F2A3F,stroke:#14B8A6,color:#fff;
    classDef c fill:#E6F5F1,stroke:#0D9488,color:#0F2A3F;
    class DB,DZ db;
    class T,C1,C2 c;
```


---

<!-- deck-preview -->
## 🎞️ Presentación

<p align="center">
  <a href="documentacion/DEBEZIUM.pdf">
    <img width="70%" src="documentacion/imagenes/deck-preview.png" alt="Deck (primera slide)">
  </a>
</p>

> Deck completo (8 páginas) en [`DEBEZIUM.pdf`](documentacion/DEBEZIUM.pdf).
