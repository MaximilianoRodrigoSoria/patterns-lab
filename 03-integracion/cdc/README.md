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

# CDC — Change Data Capture

> Módulo del *Software Architecture Lab*. Demuestra **un único concepto**: derivar un **flujo de
> eventos de cambio** (INSERT/UPDATE/DELETE) leyendo el **log de transacciones** de la base, en
> vez de que la aplicación publique eventos a mano.

**Categoría:** integración
**Stack:** Spring Boot 3 · Java 21 · Docker Compose (log de cambios simulado)
**Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)

> **Relación con [`debezium`](../debezium) y [`outbox-pattern`](../../01-arquitectura/outbox-pattern):**
> Debezium es la **herramienta** de CDC más usada; y CDC leyendo la tabla outbox es el combo
> *Outbox + CDC* para publicar eventos sin polling.

---

## Conceptos clave

| Término | Significado |
|---|---|
| **CDC** | Capturar los cambios de datos de una base y emitirlos como eventos. |
| **Transaction log** | El WAL / redo log / binlog donde la base registra cada cambio. |
| **LSN** | Log Sequence Number: la posición creciente en el log. |
| **After-image** | El estado de la fila después del cambio (null en un DELETE). |

---

## 1. ¿Qué problema resuelve?

Quiero que otros sistemas (un buscador, un data warehouse, un caché, otro microservicio) se
enteren de **cada cambio** en mi base — sin modificar la aplicación para que publique eventos, y
sin hacer *polling* que pierde cambios intermedios. CDC lee el **log de transacciones** que la
base ya mantiene para su durabilidad y **deriva** de ahí un flujo confiable de eventos de
cambio, con bajísimo impacto sobre la base y sin perderse nada.

## 2. ¿Cuándo utilizarlo?

- **Replicar** cambios a otros almacenes (search, cache, warehouse, réplicas).
- **Integrar** sistemas legacy sin tocar su código (solo se lee su log).
- Alimentar pipelines de **streaming/ETL** en near-real-time.
- Como transporte del **Outbox** (Outbox + CDC) para publicar sin polling.

## 3. ¿Cuándo NO utilizarlo?

- Cuando la app **ya** publica eventos de dominio ricos (a veces es suficiente).
- Si solo necesitás el estado actual, no la corriente de cambios.
- Cuando no tenés acceso al **log** de la base o su formato es inestable.

## 4. ¿Qué alternativas existen?

- **Publicar eventos desde la app** (dominio) — más semántico, más acoplado.
- **Polling con timestamps/versión** — simple pero pierde cambios intermedios y castiga la base.
- **Triggers** que escriben a una tabla de auditoría — invasivos y con overhead.
- **Outbox** (evento dentro de la transacción) — combinable con CDC.

## 5. ¿Cómo funciona internamente?

```
App → INSERT/UPDATE/DELETE en la base
         └─ la base lo registra en su TRANSACTION LOG (WAL/binlog), con LSN creciente
CDC (capturador) lee el log desde su LSN → emite eventos de cambio:
   { lsn, op: INSERT|UPDATE|DELETE, table, pk, after }
```

En la demo, [`ProductRepository`](./backend/src/main/java/com/ar/laboratory/cdc/ProductRepository.java)
escribe al store y al [`ChangeLog`](./backend/src/main/java/com/ar/laboratory/cdc/ChangeLog.java)
(el log simulado). Diagrama en [`documentacion/Diagrama.mmd`](./documentacion/Diagrama.mmd).

## 6. Implementación paso a paso

1. La base registra cada cambio en su log (WAL/binlog) — acá lo simula `ChangeLog`.
2. Un **capturador** lee el log desde su último LSN.
3. Convierte cada entrada en un **evento de cambio** (op, tabla, pk, after).
4. Publica esos eventos (a Kafka, típicamente).
5. En producción: **Debezium** hace 2–4 sin tocar la app (ver módulo `debezium`).

## 7. Ejecución local con Docker Compose

```bash
cd patterns-lab/03-integracion/cdc
docker compose up --build      # API en :8080

curl -X POST "localhost:8080/products/P1?name=Teclado&price=1500"   # INSERT
curl -X PUT  "localhost:8080/products/P1?name=Teclado&price=1300"   # UPDATE
curl -X DELETE localhost:8080/products/P1                            # DELETE
curl "localhost:8080/cdc/changes?since=0"                            # el flujo de cambios
```

## 8. Ventajas y desventajas

**Ventajas**
- Captura **todos** los cambios sin perder intermedios (a diferencia del polling).
- **No invasivo**: no hay que tocar la app (con Debezium).
- Bajo impacto en la base (lee el log, no consulta tablas).
- Base de replicación, cache-invalidation y pipelines de datos.

**Desventajas**
- Acopla al **formato del log**/esquema de la base.
- Los cambios de esquema (migraciones) hay que manejarlos.
- Requiere infraestructura (conector CDC + broker).

## 9. Trade-offs

Se **gana** un flujo de cambios completo y de bajo impacto, sin tocar la aplicación. Se
**resigna** desacople del modelo físico: los eventos reflejan filas y columnas, no
necesariamente conceptos de dominio (para eso, eventos de dominio / Outbox). CDC y eventos de
dominio son complementarios.

## 10. Referencias

- Martin Kleppmann — *Change Data Capture* (*Designing Data-Intensive Applications*).
- Debezium — *What is CDC*: https://debezium.io/documentation/faq/
- Confluent — *No More Silos: CDC*: https://www.confluent.io/blog/
- Microsoft — *Change Data Capture* (SQL Server docs).

---

## Estructura de esta carpeta

```text
cdc/
├── README.md · docker-compose.yml
├── backend/src/main/java/com/ar/laboratory/cdc/
│   ├── CdcApplication.java
│   ├── ChangeLog.java          # el transaction log simulado (LSN + eventos)
│   ├── ProductRepository.java  # cada op de datos escribe al store y al log
│   └── CdcController.java       # /products (INSERT/UPDATE/DELETE), /cdc/changes
├── documentacion/  # CDC.pptx · ADR.md · Diagrama.mmd
└── extras/postman_collection.json
```


---

<!-- diagrama-mermaid -->
## 📊 Diagrama

```mermaid
%% CDC: la base registra cambios en su log; el capturador los emite como eventos
%% Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256
%% LinkedIn: https://www.linkedin.com/in/soriamaximilianorodrigo/
flowchart LR
    App[App] -->|INSERT/UPDATE/DELETE| DB[(Base)]
    DB -->|registra| LOG[Transaction log - WAL/binlog]
    LOG -->|lee desde LSN| CAP[Capturador CDC]
    CAP -->|eventos de cambio| K[[Kafka / consumidores]]
    K --> S[Search]
    K --> W[Data Warehouse]
    K --> C[Cache]
    classDef db fill:#0F2A3F,stroke:#14B8A6,color:#fff;
    classDef c fill:#E6F5F1,stroke:#0D9488,color:#0F2A3F;
    class DB,LOG db;
    class CAP,S,W,C c;
```


---

<!-- deck-preview -->
## 🎞️ Presentación

<p align="center">
  <a href="documentacion/CDC.pdf">
    <img width="70%" src="documentacion/imagenes/deck-preview.png" alt="Deck (primera slide)">
  </a>
</p>

> Deck completo (8 páginas) en [`CDC.pdf`](documentacion/CDC.pdf).
