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

# Multi-tenancy — aislamiento por columna discriminadora (`tenant_id`)

> Módulo del *Software Architecture Lab*. Demuestra **un único concepto**: cómo servir a varios
> clientes (tenants) desde una **base y tabla compartidas**, aislando sus datos con una columna
> `tenant_id` y un `TenantContext` resuelto desde el header `X-Tenant-ID`.

**Categoría:** persistencia
**Stack:** Spring Boot 3 · Spring Data JPA · Hibernate · H2 (embebido) · Java 21 · Docker Compose
**Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)

---

## Conceptos clave

| Término | Significado |
|---|---|
| **Tenant** | Un cliente/organización que usa la app; sus datos deben quedar aislados. |
| **Discriminador** | Columna `tenant_id` que separa lógicamente los datos en una tabla compartida. |
| **`TenantContext`** | ThreadLocal con el tenant activo de la request. |
| **Aislamiento lógico** | La separación depende del filtro por `tenant_id`, no de tablas/bases físicas. |

---

## 1. ¿Qué problema resuelve?

Un producto **SaaS** atiende a muchos clientes con la misma aplicación, pero los datos de un
cliente **no pueden verse** desde otro. Montar una base por cliente aísla al máximo pero es caro
de operar. La multi-tenancy **por columna discriminadora** resuelve el aislamiento con **una sola
base y tabla**: cada fila lleva `tenant_id` y todas las consultas filtran por el tenant actual,
resuelto desde el header `X-Tenant-ID`. El mismo endpoint devuelve **datos distintos por tenant**,
con el mínimo costo de infraestructura.

## 2. ¿Cuándo utilizarlo?

- SaaS **B2B** con muchos tenants y datos por tenant relativamente **pequeños/medianos**.
- Cuando el **costo operativo** importa: una base, una migración, un despliegue para todos.
- **Onboarding** frecuente de tenants (crear un tenant = insertar filas, no aprovisionar infra).
- Cuando un aislamiento **lógico** (bien controlado) es suficiente para el negocio.

## 3. ¿Cuándo NO utilizarlo?

- Requisitos de **aislamiento fuerte** (regulatorio) que exigen datos físicamente separados.
- Tenants con **volúmenes muy dispares** (riesgo de *noisy neighbor* en la tabla compartida).
- Cuando cada tenant necesita **esquema o extensiones propias** → schema/base por tenant.
- Si no podés garantizar que **toda** consulta filtre por `tenant_id` (riesgo de fuga de datos).

## 4. ¿Qué alternativas existen (las 3 estrategias)?

- **Database per tenant**: una base por cliente. Máximo aislamiento, máximo costo/operación.
- **Schema per tenant**: un esquema por cliente en la misma base. Aislamiento intermedio;
  migraciones por esquema.
- **Discriminator column** (esta demo): una tabla con `tenant_id`. La **más barata y simple**;
  aislamiento **lógico**, dependiente del filtro. Se eligió por costo y simplicidad del demo.

## 5. ¿Cómo funciona internamente?

```
Request  (X-Tenant-ID: acme)                 Request  (X-Tenant-ID: globex)
  └─ TenantFilter → TenantContext.set("acme")   └─ TenantFilter → set("globex")

GET /customers  →  service.list()
   └─ tenant = TenantContext.require()
   └─ repo.findByTenantId(tenant)  →  SELECT * FROM customers WHERE tenant_id = ?
         acme   → [Maxi (ACME), Ana (ACME)]
         globex → [Juan (Globex)]        ← mismo endpoint, datos distintos
```

El [`TenantFilter`](./backend/src/main/java/com/ar/laboratory/multitenancy/TenantFilter.java)
puebla el [`TenantContext`](./backend/src/main/java/com/ar/laboratory/multitenancy/TenantContext.java);
el [`CustomerService`](./backend/src/main/java/com/ar/laboratory/multitenancy/CustomerService.java)
estampa y filtra por `tenantId`. Diagrama en
[`documentacion/Diagrama.mmd`](./documentacion/Diagrama.mmd).

## 6. Implementación paso a paso

1. **Discriminador:** la entidad [`Customer`](./backend/src/main/java/com/ar/laboratory/multitenancy/Customer.java) lleva `tenant_id` (no nulo).
2. **Contexto:** `TenantContext` (ThreadLocal) con el tenant activo.
3. **Resolver el tenant:** `TenantFilter` lee `X-Tenant-ID` → contexto y lo limpia al final.
4. **Filtrar siempre:** el repositorio expone `findByTenantId` / `findByIdAndTenantId`.
5. **Estampar al crear:** el servicio pone el `tenantId` del contexto; sin tenant → **400**.

## 7. Ejecución local con Docker Compose

```bash
cd patterns-lab/04-persistencia/multi-tenancy
docker compose up --build      # API en :8080 (H2 embebido)

# 1) clientes del tenant "acme"
curl localhost:8080/customers -H 'X-Tenant-ID: acme'
#   -> [{"tenantId":"acme","name":"Maxi (ACME)",...},{"tenantId":"acme","name":"Ana (ACME)",...}]

# 2) mismo endpoint, tenant "globex" -> OTROS datos (aislamiento)
curl localhost:8080/customers -H 'X-Tenant-ID: globex'
#   -> [{"tenantId":"globex","name":"Juan (Globex)",...}]

# 3) crear un cliente en "acme" (se estampa el tenant del header)
curl -X POST localhost:8080/customers -H 'Content-Type: application/json' -H 'X-Tenant-ID: acme' \
     -d '{"name":"Nuevo","email":"nuevo@acme.com"}'

# 4) sin header X-Tenant-ID -> 400 (no hay tenant activo)
curl -i localhost:8080/customers
#   -> HTTP/1.1 400  {"error":"missing_tenant",...}
```

## 8. Ventajas y desventajas

**Ventajas**
- Costo mínimo: una base, una tabla, una migración, un despliegue para todos.
- Onboarding de tenants trivial (insertar filas, no aprovisionar infra).
- Transparente para la lógica: el filtro por tenant se resuelve en el borde.

**Desventajas**
- Aislamiento **lógico**: un filtro olvidado = fuga de datos entre tenants (riesgo serio).
- **Noisy neighbor**: un tenant grande puede degradar a los demás en la tabla compartida.
- Índices/consultas deben incluir `tenant_id`; el borrado real de un tenant es más delicado.

## 9. Trade-offs

Se **gana** simplicidad y costo bajísimo a cambio de **resignar** aislamiento físico: la seguridad
recae en filtrar **siempre** por `tenant_id`. Frente a **base/esquema por tenant**, el discriminador
es el más barato y el que peor aísla; conviene cuando los tenants son muchos y livianos y el
control de acceso es riguroso. Regla práctica: **discriminador para arrancar y escalar en cantidad
de tenants**; base/esquema por tenant cuando el aislamiento fuerte lo justifique.

## 10. Referencias

- Microsoft — *Multitenant SaaS: modelos de datos por tenant*: https://learn.microsoft.com/azure/azure-sql/database/saas-tenancy-app-design-patterns
- Hibernate ORM — *Multitenancy*: https://docs.jboss.org/hibernate/orm/current/userguide/html_single/Hibernate_User_Guide.html#multitenacy
- AWS — *SaaS tenant isolation strategies*: https://docs.aws.amazon.com/whitepapers/latest/saas-architecture-fundamentals/tenant-isolation.html
- Spring Data JPA — *Reference*: https://docs.spring.io/spring-data/jpa/reference/

---

## Estructura de esta carpeta

```text
multi-tenancy/
├── README.md
├── docker-compose.yml
├── backend/
│   ├── build.gradle · Dockerfile · settings.gradle
│   └── src/main/java/com/ar/laboratory/multitenancy/
│       ├── MultiTenancyApplication.java
│       ├── Customer.java                # entidad con tenant_id (discriminador)
│       ├── CustomerRepository.java      # findByTenantId / findByIdAndTenantId
│       ├── CustomerService.java         # estampa y filtra por el tenant activo
│       ├── CustomerController.java      # mismo endpoint, datos por tenant (400 sin header)
│       ├── TenantContext.java           # ThreadLocal del tenant
│       ├── TenantFilter.java            # lee X-Tenant-ID y limpia el contexto
│       ├── MissingTenantException.java
│       └── DataSeeder.java              # precarga tenants acme y globex
├── documentacion/  # MULTI-TENANCY.pptx · MULTI-TENANCY.pdf · ADR.md · Diagrama.mmd
└── extras/postman_collection.json
```


---

<!-- diagrama-mermaid -->
## 📊 Diagrama

```mermaid
%% Multi-tenancy por discriminador: X-Tenant-ID -> TenantContext -> queries filtran por tenant_id
%% Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256
%% LinkedIn: https://www.linkedin.com/in/soriamaximilianorodrigo/
flowchart TB
    A[Request X-Tenant-ID: acme] --> FIL[TenantFilter]
    B[Request X-Tenant-ID: globex] --> FIL
    FIL -->|set ThreadLocal| CTX[TenantContext]
    SVC[CustomerService] -->|require tenant| CTX
    SVC -->|findByTenantId| DB[(customers - tenant_id compartida)]
    DB -->|WHERE tenant_id = acme| RA[solo clientes de acme]
    DB -->|WHERE tenant_id = globex| RB[solo clientes de globex]
    classDef c fill:#0F2A3F,stroke:#14B8A6,color:#fff;
    class DB,CTX c;
```


---

<!-- deck-preview -->
## 🎞️ Presentación

<p align="center">
  <a href="documentacion/MULTI-TENANCY.pdf">
    <img width="70%" src="documentacion/imagenes/deck-preview.png" alt="Deck (primera slide)">
  </a>
</p>

> Deck completo (8 páginas) en [`MULTI-TENANCY.pdf`](documentacion/MULTI-TENANCY.pdf).
