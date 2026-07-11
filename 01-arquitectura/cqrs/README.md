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

# CQRS — separar el modelo de escritura del de lectura

> Módulo del *Software Architecture Lab*. Demuestra **un único concepto**: **Command Query
> Responsibility Segregation** (CQRS), es decir, usar **modelos distintos** para escribir
> (comandos) y para leer (consultas), en lugar de un único modelo que sirva para ambas cosas.

**Categoría:** arquitectura
**Stack:** Spring Boot 3 · Java 21 · Spring Events (proyección) · Docker Compose (todo en memoria)
**Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)

> **Relación con [`event-sourcing`](../event-sourcing) y [`saga`](../saga):** CQRS suele
> combinarse con event-sourcing (los eventos alimentan las proyecciones) y con sagas (que
> orquestan comandos). Aquí se muestra CQRS **solo**, para aislar el concepto.

---

## Conceptos clave

| Término | Significado |
|---|---|
| **Comando** | Intención de cambio ("crear producto", "ajustar stock"). Va al modelo de escritura. |
| **Consulta** | Pedido de datos para mostrar. Va al modelo de lectura. |
| **Write model** | Normalizado, con reglas de negocio e invariantes. Optimizado para escribir bien. |
| **Read model** | Denormalizado, listo para pantalla. Optimizado para leer rápido. |
| **Proyección** | Componente que traduce los eventos de escritura al modelo de lectura. |

---

## 1. ¿Qué problema resuelve?

En el modelo CRUD tradicional, una misma entidad y un mismo repositorio sirven para escribir
y para leer. Cuando las lecturas son muchas y complejas (dashboards, búsquedas, reportes) y
las escrituras tienen reglas de negocio ricas, ese modelo único se vuelve un compromiso que
no satisface bien a ninguno de los dos lados. CQRS **separa** ambas responsabilidades:
un modelo de escritura enfocado en la consistencia del negocio, y uno o varios modelos de
lectura denormalizados y optimizados para consultar.

## 2. ¿Cuándo utilizarlo?

- **Asimetría** fuerte entre lecturas y escrituras (muchas lecturas, o muy distintas).
- Dominios con **reglas de negocio ricas** en la escritura y vistas complejas en la lectura.
- Cuando se quieren **varias representaciones de lectura** (una API, un buscador, un reporte).
- Combinado con **event-sourcing** o mensajería, para construir vistas materializadas.

## 3. ¿Cuándo NO utilizarlo?

- CRUD simple: agrega complejidad (dos modelos, sincronización) sin beneficio claro.
- Cuando el equipo no está listo para manejar **consistencia eventual** entre modelos.
- Si las lecturas y escrituras son simétricas y de bajo volumen.
- Como regla general en **todo** el sistema: conviene aplicarlo por *bounded context*, no global.

## 4. ¿Qué alternativas existen?

- **CRUD / modelo único** (repositorio compartido): más simple, suficiente en la mayoría de casos.
- **Vistas de base de datos / read replicas**: separación de lectura sin dos modelos de dominio.
- **Event Sourcing**: complementa a CQRS aportando el log de eventos como fuente de verdad.
- **Materialized views**: precomputar consultas sin necesariamente separar los modelos de dominio.

## 5. ¿Cómo funciona internamente?

```
        COMANDO                                 CONSULTA
  POST /commands/products                 GET /queries/products
          │                                        ▲
          ▼                                        │
  ProductCommandService                    ProductQueryService
    (valida invariantes)                     (solo lee vistas)
          │                                        │
   write store (normalizado)              read store (denormalizado)
          │                                        ▲
          └── publica evento ──► ProductProjection ┘
                                 (@EventListener actualiza el read model)
```

El write model **no conoce** al read model: solo publica eventos de dominio. La proyección
los traduce a vistas. Diagrama de secuencia en [`documentacion/Diagrama.mmd`](./documentacion/Diagrama.mmd).

> **Consistencia eventual:** aquí la proyección es **síncrona** (mismo hilo) para que la demo
> sea determinista. En un sistema real suele ser **asíncrona** (Kafka/cola), por lo que el
> read model puede ir unos milisegundos por detrás del write model.

## 6. Implementación paso a paso

1. **Lado escritura:** [`Commands`](./backend/src/main/java/com/ar/laboratory/cqrs/write/Commands.java),
   el aggregate [`Product`](./backend/src/main/java/com/ar/laboratory/cqrs/write/Product.java)
   (invariantes), [`ProductCommandService`](./backend/src/main/java/com/ar/laboratory/cqrs/write/ProductCommandService.java)
   (aplica el comando y publica el evento).
2. **Eventos de dominio:** [`DomainEvents`](./backend/src/main/java/com/ar/laboratory/cqrs/events/DomainEvents.java)
   (ProductCreated, StockAdjusted, PriceChanged).
3. **Proyección:** [`ProductProjection`](./backend/src/main/java/com/ar/laboratory/cqrs/read/ProductProjection.java)
   (`@EventListener`) actualiza el read store.
4. **Lado lectura:** [`ProductView`](./backend/src/main/java/com/ar/laboratory/cqrs/read/ProductView.java)
   (denormalizada) + [`ProductQueryService`](./backend/src/main/java/com/ar/laboratory/cqrs/read/ProductQueryService.java).
5. **APIs separadas:** `/api/v1/commands/products` (escritura) y `/api/v1/queries/products` (lectura).

## 7. Ejecución local con Docker Compose

```bash
cd patterns-lab/01-arquitectura/cqrs
docker compose up --build      # API en :8080

# COMANDO: crear un producto (devuelve el id)
curl -X POST localhost:8080/api/v1/commands/products -H 'Content-Type: application/json' \
     -d '{"name":"Teclado mecanico","priceCents":1599900,"stock":10}'

# CONSULTA: listar productos (vista denormalizada)
curl localhost:8080/api/v1/queries/products

# COMANDO: ajustar stock (reemplazar {id})
curl -X PATCH localhost:8080/api/v1/commands/products/{id}/stock \
     -H 'Content-Type: application/json' -d '{"delta":-3}'
```

La consulta devuelve la vista ya lista para pantalla:

```json
[
  { "id": "P-1a2b3c4d", "name": "Teclado mecanico", "priceCents": 1599900,
    "priceLabel": "$15,999.00", "stock": 7, "availability": "EN STOCK" }
]
```

## 8. Ventajas y desventajas

**Ventajas**
- Cada lado se optimiza por separado (escritura consistente, lectura rápida).
- Escalado independiente: se pueden replicar las lecturas sin tocar la escritura.
- Múltiples read models para distintos consumidores (API, buscador, reportes).
- El código de cada lado es más simple y enfocado.

**Desventajas**
- Más piezas y complejidad (dos modelos + proyección + sincronización).
- **Consistencia eventual**: el read model puede ir por detrás.
- Duplicación de datos entre modelos.
- Requiere disciplina de diseño (por *bounded context*, no en todos lados).

## 9. Trade-offs

Se **gana** rendimiento y flexibilidad de lectura, escalado independiente y modelos más
enfocados. Se **resigna** simplicidad: hay que mantener dos modelos y aceptar consistencia
eventual. CQRS brilla en dominios con lecturas complejas y muchas; en CRUD simple, el costo
supera al beneficio.

## 10. Referencias

- Martin Fowler — *CQRS*: https://martinfowler.com/bliki/CQRS.html
- Chris Richardson — *Pattern: CQRS*: https://microservices.io/patterns/data/cqrs.html
- Microsoft — *CQRS pattern*: https://learn.microsoft.com/azure/architecture/patterns/cqrs
- Greg Young — *CQRS Documents* (material fundacional).

---

## Estructura de esta carpeta

```text
cqrs/
├── README.md
├── docker-compose.yml
├── backend/
│   ├── build.gradle · Dockerfile · settings.gradle
│   └── src/main/java/com/ar/laboratory/cqrs/
│       ├── CqrsApplication.java
│       ├── api/      # ProductCommandController + ProductQueryController + Dtos
│       ├── write/    # Commands, Product, ProductWriteStore, ProductCommandService
│       ├── events/   # DomainEvents
│       └── read/     # ProductView, ProductReadStore, ProductProjection, ProductQueryService
├── documentacion/
│   ├── CQRS.pptx
│   ├── ADR.md
│   └── Diagrama.mmd
└── extras/
    └── postman_collection.json
```


---

<!-- diagrama-mermaid -->
## 📊 Diagrama

```mermaid
%% CQRS: comando -> evento -> proyeccion -> consulta
%% Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256
%% LinkedIn: https://www.linkedin.com/in/soriamaximilianorodrigo/
sequenceDiagram
    autonumber
    participant Cliente
    participant CmdApi as Command API
    participant CmdSvc as ProductCommandService
    participant WStore as Write Store
    participant Proj as ProductProjection
    participant RStore as Read Store
    participant QryApi as Query API

    Note over Cliente,WStore: LADO ESCRITURA (comando)
    Cliente->>CmdApi: POST /commands/products
    CmdApi->>CmdSvc: handle(CreateProduct)
    CmdSvc->>WStore: save(Product) (valida invariantes)
    CmdSvc-->>Proj: publica ProductCreated
    Proj->>RStore: put(ProductView denormalizada)
    CmdApi-->>Cliente: 202 { id }

    Note over Cliente,RStore: LADO LECTURA (consulta)
    Cliente->>QryApi: GET /queries/products
    QryApi->>RStore: findAll()
    RStore-->>QryApi: List<ProductView>
    QryApi-->>Cliente: 200 vistas listas para pantalla
```


---

<!-- deck-preview -->
## 🎞️ Presentación

<p align="center">
  <a href="documentacion/CQRS.pdf">
    <img width="70%" src="documentacion/imagenes/deck-preview.png" alt="Deck (primera slide)">
  </a>
</p>

> Deck completo (8 páginas) en [`CQRS.pdf`](documentacion/CQRS.pdf).
