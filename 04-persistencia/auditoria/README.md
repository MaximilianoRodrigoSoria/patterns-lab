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

# Auditoría automática — JPA Auditing (`@CreatedBy` / `@LastModifiedBy`)

> Módulo del *Software Architecture Lab*. Demuestra **un único concepto**: cómo registrar
> automáticamente **quién** y **cuándo** creó o modificó cada fila, usando JPA Auditing y un
> `AuditorAware` que toma el usuario del contexto — sin ensuciar la lógica de negocio.

**Categoría:** persistencia
**Stack:** Spring Boot 3 · Spring Data JPA · Hibernate · H2 (embebido) · Java 21 · Docker Compose
**Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)

---

## Conceptos clave

| Término | Significado |
|---|---|
| **JPA Auditing** | Mecanismo de Spring Data que llena campos de auditoría al persistir/actualizar. |
| **`@CreatedDate` / `@LastModifiedDate`** | Fecha de creación y de última modificación (automáticas). |
| **`@CreatedBy` / `@LastModifiedBy`** | Usuario que creó / modificó (los aporta el `AuditorAware`). |
| **`AuditorAware`** | Bean que le dice a JPA "quién es el usuario actual". |

---

## 1. ¿Qué problema resuelve?

Casi toda entidad necesita saber **cuándo** fue creada/modificada y **quién** lo hizo
(trazabilidad, soporte, cumplimiento). Escribir esa lógica a mano en cada servicio es repetitivo,
inconsistente y fácil de olvidar. JPA Auditing lo resuelve de forma **declarativa**: se anotan los
campos (`@CreatedDate`, `@LastModifiedDate`, `@CreatedBy`, `@LastModifiedBy`) y un
`AuditingEntityListener` los completa solo al guardar. El "quién" lo provee un `AuditorAware` que
lee el usuario del contexto de la request. La lógica de negocio queda **limpia**.

## 2. ¿Cuándo utilizarlo?

- Cuando necesitás **trazabilidad**: quién creó/editó y cuándo, en cada entidad.
- Requisitos de **cumplimiento/soporte** ("¿quién tocó este registro?").
- Para **evitar repetir** el seteo de fechas/usuario en cada servicio.
- Cuando alcanza con el **estado actual** de auditoría (último editor y fecha).

## 3. ¿Cuándo NO utilizarlo?

- Cuando necesitás el **historial completo** de cambios → usá Hibernate **Envers** o event sourcing.
- En procesos **batch/async** donde propagar el usuario es complejo (o no aplica).
- Si la auditoría debe vivir **fuera de la app** (obligatoria a nivel base) → triggers.
- Cuando no hay concepto de "usuario actual" y solo importa la fecha (auditoría parcial).

## 4. ¿Qué alternativas existen?

- **Setear a mano** en cada servicio: simple pero repetitivo y frágil.
- **Triggers de base de datos**: llenan fecha/usuario en la DB; opacos y acoplados al motor.
- **Hibernate Envers**: historial completo con tablas `_AUD` (más potente, más pesado).
- **AOP propio**: un aspecto alrededor de los `save` (reinventa lo que ya da JPA Auditing).

## 5. ¿Cómo funciona internamente?

```
Request  (header X-User: ana)
  └─ UserContextFilter → UserContext.set("ana")   (ThreadLocal)

service.save(document)
  └─ AuditingEntityListener (por @EntityListeners)
        ├─ @CreatedDate / @LastModifiedDate → Instant.now()
        └─ @CreatedBy / @LastModifiedBy     → AuditorAware.getCurrentAuditor()
                                                 └─ lee UserContext → "ana"  (o "system")
  → INSERT/UPDATE con createdBy/updatedBy y fechas ya completas
```

El listener completa fechas y usuario; el
[`AuditorConfig`](./backend/src/main/java/com/ar/laboratory/auditoria/AuditorConfig.java) define
el `AuditorAware`, poblado por
[`UserContextFilter`](./backend/src/main/java/com/ar/laboratory/auditoria/UserContextFilter.java).
Diagrama en [`documentacion/Diagrama.mmd`](./documentacion/Diagrama.mmd).

## 6. Implementación paso a paso

1. **Activar:** `@EnableJpaAuditing(auditorAwareRef = "auditorAware")` en la aplicación.
2. **Anotar la entidad:** `@EntityListeners(AuditingEntityListener.class)` + los 4 campos anotados.
3. **AuditorAware:** un bean que devuelve el usuario actual (del contexto), con default `"system"`.
4. **Poblar el contexto:** un filtro lee `X-User` → `UserContext` (ThreadLocal) y lo limpia al final.
5. **Guardar:** el servicio hace `save(...)` **sin tocar** los campos de auditoría; se llenan solos.

## 7. Ejecución local con Docker Compose

```bash
cd patterns-lab/04-persistencia/auditoria
docker compose up --build      # API en :8080 (H2 embebido)

# 1) crear como "maxi" (header X-User)
curl -X POST localhost:8080/documents -H 'Content-Type: application/json' -H 'X-User: maxi' \
     -d '{"title":"Acta","content":"v1"}'
#   -> {...,"createdBy":"maxi","updatedBy":"maxi","createdAt":"...","updatedAt":"..."}

# 2) actualizar como "ana": cambian updatedBy/updatedAt, se conservan los de creación
curl -X PUT localhost:8080/documents/1 -H 'Content-Type: application/json' -H 'X-User: ana' \
     -d '{"title":"Acta","content":"v2"}'
#   -> {...,"createdBy":"maxi","updatedBy":"ana","createdAt":"(igual)","updatedAt":"(nuevo)"}

# 3) sin header X-User -> createdBy/updatedBy = "system"
curl -X POST localhost:8080/documents -H 'Content-Type: application/json' \
     -d '{"title":"Anon","content":"x"}'
#   -> {...,"createdBy":"system","updatedBy":"system"}
```

## 8. Ventajas y desventajas

**Ventajas**
- Los campos se llenan automáticamente: cero código repetido en los servicios.
- Declarativo y estándar de Spring Data; se extiende a cualquier entidad.
- Consistente: imposible olvidarse de auditar un `save`.

**Desventajas**
- Depende del contexto: hay que poblar (y limpiar) el usuario por request.
- En hilos **async/batch** el usuario debe propagarse a mano.
- Guarda el **estado actual** (último editor/fecha), no el historial completo.

## 9. Trade-offs

Se **gana** una auditoría uniforme y sin boilerplate a cambio de **resignar** el historial
completo (solo queda el último cambio) y de asumir la gestión del "usuario actual" (ThreadLocal,
propagación en async). Frente a **Envers**, JPA Auditing es liviano pero no versiona; frente a los
**triggers**, vive en la app (portable y visible) pero no cubre escrituras hechas por fuera. Regla
práctica: **JPA Auditing para el "quién/cuándo" actual**; Envers/event sourcing si necesitás historia.

## 10. Referencias

- Spring Data JPA — *Auditing*: https://docs.spring.io/spring-data/jpa/reference/auditing.html
- Spring Data — *AuditorAware*: https://docs.spring.io/spring-data/commons/docs/current/api/org/springframework/data/domain/AuditorAware.html
- Hibernate Envers — *Historial de entidades*: https://docs.jboss.org/hibernate/orm/current/userguide/html_single/Hibernate_User_Guide.html#envers
- Baeldung — *JPA/Hibernate Auditing*: https://www.baeldung.com/database-auditing-jpa

---

## Estructura de esta carpeta

```text
auditoria/
├── README.md
├── docker-compose.yml
├── backend/
│   ├── build.gradle · Dockerfile · settings.gradle
│   └── src/main/java/com/ar/laboratory/auditoria/
│       ├── AuditoriaApplication.java   # @EnableJpaAuditing
│       ├── Document.java               # @EntityListeners + los 4 campos anotados
│       ├── DocumentRepository.java
│       ├── DocumentService.java        # save() sin tocar la auditoría
│       ├── DocumentController.java     # POST / PUT / GET
│       ├── AuditorConfig.java          # bean AuditorAware
│       ├── UserContext.java            # ThreadLocal del usuario
│       └── UserContextFilter.java      # lee X-User y limpia el contexto
├── documentacion/  # AUDITORIA.pptx · AUDITORIA.pdf · ADR.md · Diagrama.mmd
└── extras/postman_collection.json
```


---

<!-- diagrama-mermaid -->
## 📊 Diagrama

```mermaid
%% JPA Auditing: el AuditorAware toma el usuario del header y el listener llena los 4 campos
%% Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256
%% LinkedIn: https://www.linkedin.com/in/soriamaximilianorodrigo/
flowchart TB
    REQ[Request con header X-User: ana] --> FIL[UserContextFilter]
    FIL -->|set en ThreadLocal| CTX[UserContext]
    SVC[DocumentService.save] --> LST[AuditingEntityListener]
    LST -->|@CreatedDate / @LastModifiedDate| TIME[fecha automatica]
    LST -->|@CreatedBy / @LastModifiedBy| AW[AuditorAware]
    AW -->|lee| CTX
    TIME --> DOC[(documents: quien y cuando)]
    AW --> DOC
    classDef c fill:#0F2A3F,stroke:#14B8A6,color:#fff;
    class DOC,LST c;
```


---

<!-- deck-preview -->
## 🎞️ Presentación

<p align="center">
  <a href="documentacion/AUDITORIA.pdf">
    <img width="70%" src="documentacion/imagenes/deck-preview.png" alt="Deck (primera slide)">
  </a>
</p>

> Deck completo (8 páginas) en [`AUDITORIA.pdf`](documentacion/AUDITORIA.pdf).
