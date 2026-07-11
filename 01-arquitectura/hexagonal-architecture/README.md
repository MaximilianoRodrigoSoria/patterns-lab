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

# Arquitectura Hexagonal — Ports & Adapters

> Módulo del *Software Architecture Lab*. Demuestra **un único concepto**: aislar el núcleo
> de negocio (dominio + aplicación) de todo detalle externo (web, base de datos, frameworks)
> mediante **puertos** (interfaces) y **adaptadores** que los implementan.

**Categoría:** arquitectura
**Stack:** Spring Boot 3 · Java 21 · Docker Compose (dominio sin dependencias de framework)
**Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)

> **Relación con [`clean-architecture`](../clean-architecture):** son primas: ambas ponen el
> dominio en el centro y aplican la *regla de dependencia* (las dependencias apuntan hacia
> adentro). Hexagonal habla de puertos/adaptadores; Clean, de capas concéntricas y casos de uso.

---

## Conceptos clave

| Término | Significado |
|---|---|
| **Hexágono (núcleo)** | Dominio + aplicación: la lógica de negocio, sin frameworks. |
| **Puerto** | Interfaz que define un punto de contacto del núcleo con el exterior. |
| **Puerto de entrada** (driving) | Lo que la app ofrece (casos de uso); lo usan los adaptadores de entrada. |
| **Puerto de salida** (driven) | Lo que la app necesita (persistencia); lo implementan los adaptadores de salida. |
| **Adaptador** | Implementación concreta de un puerto (controller REST, repositorio en memoria/JPA). |

---

## 1. ¿Qué problema resuelve?

En una arquitectura tradicional en capas, la lógica de negocio termina **acoplada** al
framework web y a la base de datos: cambiar de REST a mensajería, o de JPA a otra base,
obliga a tocar el corazón del sistema. Hexagonal invierte las dependencias: el núcleo define
**puertos** (interfaces) y los detalles externos son **adaptadores** intercambiables. El
negocio no sabe si lo invocan por HTTP o por CLI, ni si persiste en memoria o en Postgres.

## 2. ¿Cuándo utilizarlo?

- Aplicaciones con **lógica de negocio rica** que debe sobrevivir a cambios de tecnología.
- Cuando se busca **alta testeabilidad** del dominio (sin levantar web ni base).
- Sistemas con **múltiples formas de entrada/salida** (REST, mensajería, batch, CLI).
- Como base sólida antes de crecer hacia microservicios.

## 3. ¿Cuándo NO utilizarlo?

- CRUD trivial o prototipos: la indirección de puertos/adaptadores agrega ceremonia.
- Equipos chicos con dominios simples donde el costo supera al beneficio.
- Cuando la app es esencialmente "pasar datos de la web a la base" sin reglas propias.

## 4. ¿Qué alternativas existen?

- **Arquitectura en capas** clásica (controller → service → repository): más simple, más acoplada.
- **Clean Architecture**: misma idea con vocabulario de capas concéntricas y casos de uso.
- **Onion Architecture**: variante concéntrica muy cercana a hexagonal.
- **Vertical slice / feature-based**: organiza por caso de uso en lugar de por capa técnica.

## 5. ¿Cómo funciona internamente?

```
        (driving)                    NÚCLEO                    (driven)
  TaskController  ──►  ManageTasksUseCase (puerto in)
  [adaptador in]          │  implementado por TaskService
                          │            └─ usa ──►  TaskRepository (puerto out)
                          ▼                              ▲  implementado por
                     dominio: Task                 InMemoryTaskRepository [adaptador out]

  Regla de dependencia: TODO apunta hacia adentro. El dominio no importa Spring/JPA/web.
```

Wiring en la **infraestructura** ([`BeanConfig`](./backend/src/main/java/com/ar/laboratory/hexagonal/infrastructure/config/BeanConfig.java)):
es el único lugar que conoce a Spring. Diagrama en [`documentacion/Diagrama.mmd`](./documentacion/Diagrama.mmd).

## 6. Implementación paso a paso

1. **Dominio** ([`Task`](./backend/src/main/java/com/ar/laboratory/hexagonal/domain/model/Task.java)):
   POJO puro con sus invariantes.
2. **Puertos**: entrada [`ManageTasksUseCase`](./backend/src/main/java/com/ar/laboratory/hexagonal/domain/port/in/ManageTasksUseCase.java)
   y salida [`TaskRepository`](./backend/src/main/java/com/ar/laboratory/hexagonal/domain/port/out/TaskRepository.java).
3. **Aplicación** ([`TaskService`](./backend/src/main/java/com/ar/laboratory/hexagonal/application/TaskService.java)):
   implementa el puerto de entrada usando el de salida; sin anotaciones de framework.
4. **Adaptadores**: entrada [`TaskController`](./backend/src/main/java/com/ar/laboratory/hexagonal/infrastructure/in/web/TaskController.java)
   (web) y salida [`InMemoryTaskRepository`](./backend/src/main/java/com/ar/laboratory/hexagonal/infrastructure/out/persistence/InMemoryTaskRepository.java).
5. **Config**: `BeanConfig` cablea todo. Cambiar el adaptador de salida no toca el núcleo.

## 7. Ejecución local con Docker Compose

```bash
cd patterns-lab/01-arquitectura/hexagonal-architecture
docker compose up --build      # API en :8080

curl -X POST localhost:8080/api/v1/tasks -H 'Content-Type: application/json' -d '{"title":"Estudiar hexagonal"}'
curl localhost:8080/api/v1/tasks
curl -X POST localhost:8080/api/v1/tasks/{id}/done
```

## 8. Ventajas y desventajas

**Ventajas**
- Núcleo independiente del framework: sobrevive a cambios de tecnología.
- Altísima testeabilidad del dominio (tests sin Spring ni base — ver `TaskServiceTest`).
- Adaptadores intercambiables (memoria ↔ JPA ↔ mensajería) sin tocar el negocio.
- Fronteras claras y explícitas.

**Desventajas**
- Más ceremonia: interfaces y wiring extra.
- Curva de aprendizaje (in/out, driving/driven).
- Sobredimensionado para CRUD simple.

## 9. Trade-offs

Se **gana** independencia del framework, testeabilidad y flexibilidad de adaptadores. Se
**resigna** simplicidad inmediata: más archivos e indirección. Vale la pena cuando el dominio
tiene reglas propias y debe durar; en CRUD trivial, el costo supera al beneficio.

## 10. Referencias

- Alistair Cockburn — *Hexagonal Architecture (Ports and Adapters)*: https://alistair.cockburn.us/hexagonal-architecture/
- Netflix Tech Blog — *Ready for changes with Hexagonal Architecture*.
- Baeldung — *Hexagonal Architecture with Spring*: https://www.baeldung.com/hexagonal-architecture-ddd-spring
- Tom Hombergs — *Get Your Hands Dirty on Clean Architecture* (puertos/adaptadores en Java).

---

## Estructura de esta carpeta

```text
hexagonal-architecture/
├── README.md · docker-compose.yml
├── backend/
│   └── src/main/java/com/ar/laboratory/hexagonal/
│       ├── HexagonalApplication.java
│       ├── domain/            # model (Task) + port/in + port/out   ← núcleo, sin framework
│       ├── application/       # TaskService (implementa el puerto de entrada)
│       └── infrastructure/    # in/web (controller) · out/persistence · config (wiring)
├── documentacion/  # HEXAGONAL.pptx · ADR.md · Diagrama.mmd
└── extras/postman_collection.json
```


---

<!-- diagrama-mermaid -->
## 📊 Diagrama

```mermaid
%% Arquitectura Hexagonal: dependencias apuntando hacia el nucleo
%% Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256
%% LinkedIn: https://www.linkedin.com/in/soriamaximilianorodrigo/
flowchart LR
    subgraph IN[Adaptadores de entrada]
        C[TaskController REST]
    end
    subgraph CORE[Nucleo - sin framework]
        PIN[[Puerto in: ManageTasksUseCase]]
        S[TaskService]
        D[Dominio: Task]
        POUT[[Puerto out: TaskRepository]]
    end
    subgraph OUT[Adaptadores de salida]
        R[InMemoryTaskRepository]
    end

    C -->|usa| PIN
    PIN -.implementado por.- S
    S --> D
    S -->|usa| POUT
    R -.implementa.- POUT

    classDef core fill:#0F2A3F,stroke:#14B8A6,color:#fff;
    classDef adap fill:#E6F5F1,stroke:#0D9488,color:#0F2A3F;
    class PIN,S,D,POUT core;
    class C,R adap;
```


---

<!-- deck-preview -->
## 🎞️ Presentación

<p align="center">
  <a href="documentacion/HEXAGONAL.pdf">
    <img width="70%" src="documentacion/imagenes/deck-preview.png" alt="Deck (primera slide)">
  </a>
</p>

> Deck completo (8 páginas) en [`HEXAGONAL.pdf`](documentacion/HEXAGONAL.pdf).
