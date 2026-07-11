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

# Strangler Fig — migrar un legacy de forma incremental

> Módulo del *Software Architecture Lab*. Demuestra **un único concepto**: reemplazar un
> sistema legacy **poco a poco**, poniendo una **fachada** delante que enruta cada operación al
> sistema viejo o al nuevo, hasta que el legacy queda sin uso y se retira — sin un *big bang*.

**Categoría:** arquitectura
**Stack:** Spring Boot 3 · Java 21 · Docker Compose (fachada + legacy + modern en una app)
**Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)

> El nombre viene de la *higuera estranguladora*: crece alrededor de un árbol, lo va cubriendo
> y termina reemplazándolo. Igual que la nueva app "estrangula" al legacy operación por operación.

---

## Conceptos clave

| Término | Significado |
|---|---|
| **Fachada (strangler facade)** | Punto de entrada que enruta cada request a legacy o al nuevo. |
| **Cutover** | Mover una operación del legacy al nuevo sistema. |
| **Migración incremental** | Reemplazar de a poco, no todo de golpe (*big bang*). |
| **Coexistencia** | Legacy y nuevo conviven mientras dura la migración. |

---

## 1. ¿Qué problema resuelve?

Reescribir un sistema grande de una sola vez (*big bang rewrite*) es riesgoso: mucho tiempo sin
entregar valor y un corte final enorme y peligroso. El patrón Strangler Fig permite migrar
**de forma incremental**: una fachada delante del legacy enruta cada operación; a medida que se
reescribe una funcionalidad, se **corta** su tráfico hacia el nuevo sistema. El legacy y el
nuevo **coexisten**, se entrega valor continuamente y, cuando ya no queda tráfico en el legacy,
se lo retira.

## 2. ¿Cuándo utilizarlo?

- **Modernizar** un monolito o legacy grande sin frenar el negocio.
- Cuando un *big bang rewrite* es demasiado **riesgoso** o largo.
- Para migrar por **módulos/operaciones** y poder revertir fácil.
- Cuando se necesita **entregar valor** durante toda la migración.

## 3. ¿Cuándo NO utilizarlo?

- Sistemas **chicos** donde una reescritura directa es más simple y barata.
- Cuando **no se puede** poner una fachada/intermediario delante del legacy.
- Migraciones triviales que se hacen en un solo paso sin riesgo.

## 4. ¿Qué alternativas existen?

- **Big bang rewrite**: reescribir todo y cortar de una vez (simple de planear, muy riesgoso).
- **Branch by abstraction**: introducir una abstracción en el código y cambiar la implementación
  por dentro (útil dentro de un mismo codebase).
- **Parallel run**: correr legacy y nuevo en paralelo y comparar resultados antes de cortar.
- **Feature flags / canary**: cortar por porcentaje de tráfico en vez de por operación.

## 5. ¿Cómo funciona internamente?

```
Cliente ──►  [ Strangler Facade ]
                 router.target("price")   = "modern"  → ModernProductOps
                 router.target("catalog") = "legacy"  → LegacyProductOps
             (migración parcial: price ya migrado, catalog todavía en legacy)

  POST /admin/migrate?operation=catalog&target=modern   → corta catalog al nuevo
  ... cuando todas las operaciones están en 'modern', se retira el legacy.
```

La [`MigrationRouter`](./backend/src/main/java/com/ar/laboratory/strangler/routing/MigrationRouter.java)
guarda el destino por operación; la [`StranglerController`](./backend/src/main/java/com/ar/laboratory/strangler/api/StranglerController.java)
delega según ese destino. Diagrama en [`documentacion/Diagrama.mmd`](./documentacion/Diagrama.mmd).

## 6. Implementación paso a paso

1. **Contrato común** [`ProductOps`](./backend/src/main/java/com/ar/laboratory/strangler/ops/ProductOps.java):
   lo implementan legacy y modern.
2. **Legacy y modern**: dos implementaciones (el campo `servedBy` muestra cuál respondió).
3. **Router de migración**: por operación, decide legacy o modern (empieza parcial).
4. **Fachada**: un único punto de entrada que delega según el router.
5. **Admin**: mover una operación en caliente para ver el cutover incremental.

## 7. Ejecución local con Docker Compose

```bash
cd patterns-lab/01-arquitectura/strangler-fig
docker compose up --build      # API en :8080

curl localhost:8080/admin/migration        # {"price":"modern","catalog":"legacy"}
curl localhost:8080/shop/price/KB-01        # servedBy: modern
curl localhost:8080/shop/catalog            # servedBy: legacy
# cutover en caliente:
curl -X POST "localhost:8080/admin/migrate?operation=catalog&target=modern"
curl localhost:8080/shop/catalog            # ahora servedBy: modern
```

## 8. Ventajas y desventajas

**Ventajas**
- Migración de bajo riesgo: incremental y reversible.
- Se entrega valor durante toda la transición.
- Legacy y nuevo coexisten; se corta operación por operación.
- Fácil de revertir un cutover si algo sale mal.

**Desventajas**
- La fachada y el enrutamiento agregan complejidad temporal.
- Hay que mantener **dos sistemas** mientras dura la migración.
- Riesgo de una migración **eterna** si no se termina de retirar el legacy.
- Posible duplicación de datos/lógica durante la coexistencia.

## 9. Trade-offs

Se **gana** seguridad y continuidad: se moderniza sin frenar el negocio ni arriesgar un corte
gigante. Se **resigna** simplicidad durante la transición (dos sistemas + fachada) y disciplina
para **terminar** la migración. Frente al big bang, casi siempre conviene en sistemas grandes.

## 10. Referencias

- Martin Fowler — *StranglerFigApplication*: https://martinfowler.com/bliki/StranglerFigApplication.html
- Microsoft — *Strangler Fig pattern*: https://learn.microsoft.com/azure/architecture/patterns/strangler-fig
- Sam Newman — *Monolith to Microservices* (capítulo sobre Strangler).
- Chris Richardson — *Refactoring to microservices*: https://microservices.io/refactoring/

---

## Estructura de esta carpeta

```text
strangler-fig/
├── README.md · docker-compose.yml
├── backend/src/main/java/com/ar/laboratory/strangler/
│   ├── StranglerApplication.java
│   ├── ops/       # ProductOps + LegacyProductOps + ModernProductOps
│   ├── routing/   # MigrationRouter (destino por operación)
│   └── api/       # StranglerController (fachada) + AdminController (cutover)
├── documentacion/  # STRANGLER-FIG.pptx · ADR.md · Diagrama.mmd
└── extras/postman_collection.json
```


---

<!-- diagrama-mermaid -->
## 📊 Diagrama

```mermaid
%% Strangler Fig: fachada que enruta por operacion a legacy o modern (migracion incremental)
%% Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256
%% LinkedIn: https://www.linkedin.com/in/soriamaximilianorodrigo/
flowchart LR
    Cli[Cliente]
    subgraph F[Strangler Facade]
        R[MigrationRouter - destino por operacion]
    end
    L[Legacy]
    M[Modern - nuevo]

    Cli -->|/shop/price| R
    Cli -->|/shop/catalog| R
    R -->|price = modern| M
    R -->|catalog = legacy| L
    Admin[/admin/migrate/] -.corta operaciones.-> R

    classDef f fill:#0F2A3F,stroke:#14B8A6,color:#fff;
    classDef leg fill:#FDE7EC,stroke:#E11D48,color:#7F1D1D;
    classDef mod fill:#E6F5F1,stroke:#0D9488,color:#0F2A3F;
    class R f;
    class L leg;
    class M mod;
```


---

<!-- deck-preview -->
## 🎞️ Presentación

<p align="center">
  <a href="documentacion/STRANGLER-FIG.pdf">
    <img width="70%" src="documentacion/imagenes/deck-preview.png" alt="Deck (primera slide)">
  </a>
</p>

> Deck completo (8 páginas) en [`STRANGLER-FIG.pdf`](documentacion/STRANGLER-FIG.pdf).
