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

# Bloqueo Optimista — JPA `@Version` contra el *lost update*

> Módulo del *Software Architecture Lab*. Demuestra **un único concepto**: cómo evitar que dos
> actualizaciones concurrentes sobre la misma fila se pisen (*lost update*) usando una columna
> `@Version` de JPA, **sin bloquear** la fila por adelantado.

**Categoría:** persistencia
**Stack:** Spring Boot 3 · Spring Data JPA · Hibernate · H2 (embebido) · Java 21 · Docker Compose
**Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)

---

## Conceptos clave

| Término | Significado |
|---|---|
| **Lost update** | Dos transacciones leen la misma fila y la actualizan; la segunda pisa a la primera. |
| **`@Version`** | Columna que Hibernate incrementa en cada UPDATE y usa en el `WHERE`. |
| **Optimista** | Asume que el conflicto es raro: no bloquea, detecta el choque al escribir. |
| **409 Conflict** | Respuesta HTTP cuando la versión enviada ya no coincide con la persistida. |

---

## 1. ¿Qué problema resuelve?

Cuando dos usuarios leen la **misma fila** y la actualizan casi al mismo tiempo, la última
escritura **pisa** a la anterior sin enterarse: el primer cambio se pierde (*lost update*).
El bloqueo optimista lo resuelve agregando una columna `@Version`: Hibernate la incrementa en
cada UPDATE y la incluye en el `WHERE`. Si la fila ya fue modificada por otro, el UPDATE afecta
**0 filas** y se lanza `ObjectOptimisticLockingFailureException`. Así nunca se pierde una
actualización silenciosamente: el segundo escritor **se entera** y puede releer y reintentar.

## 2. ¿Cuándo utilizarlo?

- Cuando la **contención es baja**: los conflictos existen pero son poco frecuentes.
- En operaciones **read-modify-write** sobre una entidad (editar un perfil, un saldo, un stock).
- Cuando querés **alto throughput**: no bloqueás filas, solo detectás el choque al escribir.
- En APIs REST con edición concurrente (mapea naturalmente a `ETag`/`If-Match` → 409/412).

## 3. ¿Cuándo NO utilizarlo?

- Con **alta contención** sobre la misma fila: habría demasiados reintentos → usá pesimista.
- Cuando **no podés reintentar** de forma segura (efectos colaterales no idempotentes).
- Si necesitás **serializar** el acceso sí o sí (reserva de una única butaca, ver `pessimistic-lock`).
- Procesos batch de un solo escritor donde no hay concurrencia real.

## 4. ¿Qué alternativas existen?

- **Bloqueo pesimista** (`SELECT ... FOR UPDATE`): bloquea la fila mientras se trabaja; mejor con
  alta contención (ver el módulo [`pessimistic-lock`](../pessimistic-lock)).
- **Aislamiento `SERIALIZABLE`**: la base rechaza las historias no serializables; más costoso.
- **Comparación de estado** (dirty checking manual comparando todos los campos): frágil y verboso.
- **CAS a nivel aplicación** (compare-and-swap sobre un campo): lo mismo que `@Version`, a mano.

## 5. ¿Cómo funciona internamente?

```
Cliente A            Cliente B                 Base (accounts, version=0)
  |  GET /accounts/1  (lee v0)                   |
  |                    GET /accounts/1 (lee v0)  |
  |  PUT balance,v0 -> UPDATE ... WHERE version=0 -> 1 fila, version=1  ✔ 200 OK
  |                    PUT balance,v0 -> UPDATE ... WHERE version=0 -> 0 filas ✘
  |                                             -> ObjectOptimisticLockingFailureException -> 409
```

La entidad [`Account`](./backend/src/main/java/com/ar/laboratory/optimisticlock/Account.java)
tiene el campo `@Version`. El servicio
[`AccountService`](./backend/src/main/java/com/ar/laboratory/optimisticlock/AccountService.java)
verifica primero la versión (falla rápido con `StaleVersionException`) y además confía en el
`WHERE version = ?` que agrega Hibernate al hacer flush. El controller mapea ambos a **409**.
Diagrama en [`documentacion/Diagrama.mmd`](./documentacion/Diagrama.mmd).

## 6. Implementación paso a paso

1. **Entidad:** agregar un campo `@Version` (`long`/`int`/`Instant`) a `Account`. Nunca setearlo a mano.
2. **Lectura:** el `GET` devuelve la entidad **incluyendo su `version`** (el cliente la guarda).
3. **Escritura:** el `PUT` viaja con `version`; el servicio compara y aplica el cambio.
4. **Flush:** al guardar, Hibernate emite `UPDATE ... SET version = version + 1 WHERE id = ? AND version = ?`.
5. **Conflicto:** si afecta 0 filas → `ObjectOptimisticLockingFailureException` → el controller responde **409**.

## 7. Ejecución local con Docker Compose

```bash
cd patterns-lab/04-persistencia/optimistic-lock
docker compose up --build      # API en :8080 (H2 embebido)

# 1) leer la cuenta (fijate el campo "version")
curl localhost:8080/accounts/1
#   -> {"id":1,"owner":"Maxi","balanceCents":150000,"version":0}

# 2) actualizar con la versión correcta (incrementa la versión)
curl -X PUT localhost:8080/accounts/1 -H 'Content-Type: application/json' \
     -d '{"balanceCents":200000,"version":0}'
#   -> {"id":1,...,"balanceCents":200000,"version":1}

# 3) reintentar con la versión vieja (v0) -> 409 Conflict: lost update EVITADO
curl -i -X PUT localhost:8080/accounts/1 -H 'Content-Type: application/json' \
     -d '{"balanceCents":999999,"version":0}'
#   -> HTTP/1.1 409  {"error":"version_conflict",...}
```

## 8. Ventajas y desventajas

**Ventajas**
- Sin bloqueos: excelente throughput cuando los conflictos son raros.
- Nunca hay *lost update* silencioso: el conflicto se detecta y se informa.
- Simple: una columna y una anotación; lo gestiona el proveedor JPA.
- Encaja natural con HTTP condicional (`ETag`/`If-Match` → 409/412).

**Desventajas**
- Ante conflicto el cliente debe **releer y reintentar** (lógica extra).
- Con alta contención, muchos reintentos degradan la experiencia.
- Solo protege la **fila versionada**: no reemplaza a transacciones bien pensadas.

## 9. Trade-offs

Se **gana** concurrencia y throughput (no se serializa el acceso) a cambio de **resignar**
la garantía de éxito en el primer intento: bajo conflicto, alguien reintenta. Frente al bloqueo
**pesimista**, el optimista es mejor cuando los choques son poco probables (evita el costo de
mantener locks); el pesimista gana cuando la contención es alta y reintentar sale caro. Regla
práctica: **optimista por defecto, pesimista cuando la fila es un cuello de botella disputado**.

## 10. Referencias

- Jakarta Persistence — *Optimistic Locking and Versioning*: https://jakarta.ee/specifications/persistence/
- Hibernate ORM — *Optimistic locking*: https://docs.jboss.org/hibernate/orm/current/userguide/html_single/Hibernate_User_Guide.html#locking-optimistic
- Spring Data JPA — *@Version*: https://docs.spring.io/spring-data/jpa/reference/
- Martin Fowler — *Optimistic Offline Lock*: https://martinfowler.com/eaaCatalog/optimisticOfflineLock.html

---

## Estructura de esta carpeta

```text
optimistic-lock/
├── README.md
├── docker-compose.yml
├── backend/
│   ├── build.gradle · Dockerfile · settings.gradle
│   └── src/main/java/com/ar/laboratory/optimisticlock/
│       ├── OptimisticLockApplication.java
│       ├── Account.java            # entidad con @Version
│       ├── AccountRepository.java
│       ├── AccountService.java     # chequea versión + confía en el WHERE version=?
│       ├── AccountController.java  # GET / PUT (409 en conflicto)
│       ├── StaleVersionException.java
│       └── DataSeeder.java         # precarga cuentas de ejemplo
├── documentacion/  # OPTIMISTIC-LOCK.pptx · OPTIMISTIC-LOCK.pdf · ADR.md · Diagrama.mmd
└── extras/postman_collection.json
```


---

<!-- diagrama-mermaid -->
## 📊 Diagrama

```mermaid
%% Bloqueo optimista con JPA @Version: el UPDATE lleva WHERE version = ? y evita el lost update
%% Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256
%% LinkedIn: https://www.linkedin.com/in/soriamaximilianorodrigo/
flowchart TB
    R1[Cliente A lee cuenta v0] --> W1[A modifica saldo]
    R2[Cliente B lee cuenta v0] --> W2[B modifica saldo]
    W1 -->|UPDATE ... WHERE version=0| DB[(accounts)]
    DB -->|1 fila -> version pasa a 1| OKA[A commitea OK]
    W2 -->|UPDATE ... WHERE version=0| DB
    DB -->|0 filas: version ya es 1| CONF[ObjectOptimisticLockingFailureException -> 409]
    classDef c fill:#0F2A3F,stroke:#14B8A6,color:#fff;
    class DB,CONF c;
```


---

<!-- deck-preview -->
## 🎞️ Presentación

<p align="center">
  <a href="documentacion/OPTIMISTIC-LOCK.pdf">
    <img width="70%" src="documentacion/imagenes/deck-preview.png" alt="Deck (primera slide)">
  </a>
</p>

> Deck completo (8 páginas) en [`OPTIMISTIC-LOCK.pdf`](documentacion/OPTIMISTIC-LOCK.pdf).
