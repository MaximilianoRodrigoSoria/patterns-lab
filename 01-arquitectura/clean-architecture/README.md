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

# Clean Architecture — la regla de dependencia

> Módulo del *Software Architecture Lab*. Demuestra **un único concepto**: organizar el
> código en **capas concéntricas** (Entities → Use Cases → Interface Adapters → Frameworks)
> donde las dependencias del código fuente apuntan **solo hacia adentro** — la *Dependency Rule*.

**Categoría:** arquitectura
**Stack:** Spring Boot 3 · Java 21 · Docker Compose (entidades y casos de uso sin framework)
**Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)

> **Relación con [`hexagonal-architecture`](../hexagonal-architecture):** son primas. Ambas
> ponen el dominio en el centro; Hexagonal usa *puertos/adaptadores*, Clean usa *capas
> concéntricas + boundaries + casos de uso (interactors)* con modelos de request/response.

---

## Conceptos clave

| Término | Significado |
|---|---|
| **Dependency Rule** | El código fuente depende solo hacia adentro; nada interno conoce lo externo. |
| **Entities** | Reglas de negocio más estables (capa más interna). |
| **Use Case / Interactor** | Reglas de la aplicación; orquesta entidades y gateways. |
| **Boundary** | Interfaz de entrada/salida del caso de uso (input/output boundary). |
| **Presenter** | Adaptador que transforma el response model en un view model. |

---

## 1. ¿Qué problema resuelve?

Cuando el framework, la base de datos y la UI se meten en la lógica de negocio, el sistema se
vuelve difícil de testear, de cambiar y de entender. Clean Architecture separa el software en
**anillos concéntricos** y establece que las dependencias del código apunten siempre hacia el
centro. Así, las reglas de negocio (entities y use cases) **no conocen** los detalles externos
(web, base, frameworks): esos detalles son reemplazables sin tocar el corazón del sistema.

## 2. ¿Cuándo utilizarlo?

- Aplicaciones con **lógica de negocio importante** y de larga vida.
- Cuando se quiere **independencia** de framework, base de datos y UI.
- Equipos que valoran **testeabilidad** y fronteras explícitas entre capas.
- Sistemas que deberán **cambiar de tecnología** o soportar múltiples entregas (web, CLI, jobs).

## 3. ¿Cuándo NO utilizarlo?

- CRUD simple o prototipos: la cantidad de interfaces y modelos agrega ceremonia.
- Dominios sin reglas propias (solo mover datos): no hay negocio que proteger.
- Equipos sin experiencia donde el costo de la disciplina supera el beneficio.

## 4. ¿Qué alternativas existen?

- **Hexagonal / Ports & Adapters**: misma idea, otro vocabulario (puertos/adaptadores).
- **Onion Architecture**: variante concéntrica muy cercana.
- **Capas clásicas**: más simple, más acoplada.
- **Vertical slice**: organiza por caso de uso en vez de por capa técnica.

## 5. ¿Cómo funciona internamente?

```
  Frameworks & Drivers   →  Interface Adapters  →   Use Cases    →   Entities
  (Spring, web, DB)          Controller/Presenter    Interactor        Product
        │                        │        ▲              │               ▲
        └── implementa ──────────┘        │              └── usa ────────┘
             ProductGateway               │  boundaries (interfaces) dejan
        InMemoryProductGateway            │  cruzar el flujo hacia afuera
                                          │  SIN invertir la dependencia
   Controller → CreateProductInputBoundary → Interactor → CreateProductOutputBoundary → Presenter
```

El flujo va hacia afuera (el interactor "devuelve" vía el output boundary al presenter), pero
las **dependencias del código** siguen apuntando hacia adentro gracias a las interfaces
(boundaries). Diagrama en [`documentacion/Diagrama.mmd`](./documentacion/Diagrama.mmd).

## 6. Implementación paso a paso

1. **Entities** ([`Product`](./backend/src/main/java/com/ar/laboratory/clean/entities/Product.java)):
   reglas de negocio puras.
2. **Boundaries + modelos**: [`CreateProductInputBoundary`](./backend/src/main/java/com/ar/laboratory/clean/usecase/createproduct/CreateProductInputBoundary.java),
   [`CreateProductOutputBoundary`](./backend/src/main/java/com/ar/laboratory/clean/usecase/createproduct/CreateProductOutputBoundary.java),
   y los `CreateProductRequest` / `CreateProductResponse`.
3. **Interactor** ([`CreateProductInteractor`](./backend/src/main/java/com/ar/laboratory/clean/usecase/createproduct/CreateProductInteractor.java)):
   implementa el caso de uso usando el gateway y el output boundary.
4. **Gateway (port)** [`ProductGateway`](./backend/src/main/java/com/ar/laboratory/clean/usecase/port/ProductGateway.java),
   implementado por [`InMemoryProductGateway`](./backend/src/main/java/com/ar/laboratory/clean/adapters/persistence/InMemoryProductGateway.java).
5. **Adapters**: [`ProductController`](./backend/src/main/java/com/ar/laboratory/clean/adapters/web/ProductController.java)
   y [`CreateProductPresenter`](./backend/src/main/java/com/ar/laboratory/clean/adapters/web/CreateProductPresenter.java) → `ProductViewModel`.

## 7. Ejecución local con Docker Compose

```bash
cd patterns-lab/01-arquitectura/clean-architecture
docker compose up --build      # API en :8080

curl -X POST localhost:8080/api/v1/products -H 'Content-Type: application/json' \
     -d '{"name":"Teclado mecanico","priceCents":1599900}'
curl localhost:8080/api/v1/products
```

Respuesta (view model armado por el presenter):

```json
{ "id": "P-1a2b3c4d", "name": "Teclado mecanico", "priceLabel": "$15,999.00" }
```

## 8. Ventajas y desventajas

**Ventajas**
- Independencia de framework, base de datos y UI.
- Testeabilidad altísima del negocio (ver `CreateProductInteractorTest`, sin Spring).
- Fronteras explícitas; cada capa con su propio modelo de datos.
- Los detalles externos son reemplazables sin tocar el núcleo.

**Desventajas**
- Mucha ceremonia: boundaries, request/response models, presenter.
- Curva de aprendizaje (la regla de dependencia, el flujo por boundaries).
- Sobredimensionado para CRUD simple.

## 9. Trade-offs

Se **gana** un núcleo protegido, testeable e independiente de la tecnología. Se **resigna**
simplicidad inmediata: más archivos, más indirección y mapeos entre modelos de cada capa. Como
hexagonal, brilla en dominios ricos y de larga vida; en CRUD trivial es sobrediseño.

## 10. Referencias

- Robert C. Martin — *The Clean Architecture*: https://blog.cleancoder.com/uncle-bob/2012/08/13/the-clean-architecture.html
- Robert C. Martin — *Clean Architecture* (libro, 2017).
- Baeldung — *Clean Architecture with Spring*: https://www.baeldung.com/spring-boot-clean-architecture
- Tom Hombergs — *Get Your Hands Dirty on Clean Architecture*.

---

## Estructura de esta carpeta

```text
clean-architecture/
├── README.md · docker-compose.yml
├── backend/
│   └── src/main/java/com/ar/laboratory/clean/
│       ├── CleanApplication.java
│       ├── entities/          # Product                         ← anillo interno
│       ├── usecase/           # boundaries, request/response, interactor, port (gateway)
│       ├── adapters/          # web (controller, presenter, view model) · persistence
│       └── config/            # BeanConfig (wiring)             ← anillo externo
├── documentacion/  # CLEAN.pptx · ADR.md · Diagrama.mmd
└── extras/postman_collection.json
```


---

<!-- diagrama-mermaid -->
## 📊 Diagrama

```mermaid
%% Clean Architecture: capas concentricas y la regla de dependencia (hacia adentro)
%% Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256
%% LinkedIn: https://www.linkedin.com/in/soriamaximilianorodrigo/
flowchart LR
    subgraph FD[Frameworks & Drivers]
        GW[InMemoryProductGateway]
        SP[Spring / Web]
    end
    subgraph IA[Interface Adapters]
        C[ProductController]
        P[CreateProductPresenter]
    end
    subgraph UC[Use Cases]
        IB[[InputBoundary]]
        INT[CreateProductInteractor]
        OB[[OutputBoundary]]
        PG[[ProductGateway - port]]
    end
    subgraph EN[Entities]
        E[Product]
    end

    C -->|usa| IB
    IB -.impl.- INT
    INT --> E
    INT -->|usa| PG
    GW -.implementa.- PG
    INT -->|present| OB
    P -.implementa.- OB
    C -->|arma| P

    classDef en fill:#0F2A3F,stroke:#14B8A6,color:#fff;
    classDef uc fill:#0D9488,stroke:#0B7A6F,color:#fff;
    classDef ad fill:#E6F5F1,stroke:#0D9488,color:#0F2A3F;
    class E en;
    class IB,INT,OB,PG uc;
    class C,P,GW,SP ad;
```


---

<!-- deck-preview -->
## 🎞️ Presentación

<p align="center">
  <a href="documentacion/CLEAN.pdf">
    <img width="70%" src="documentacion/imagenes/deck-preview.png" alt="Deck (primera slide)">
  </a>
</p>

> Deck completo (8 páginas) en [`CLEAN.pdf`](documentacion/CLEAN.pdf).
