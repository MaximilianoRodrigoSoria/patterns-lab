<!-- banner-badges -->
<p align="center">
  <a href="https://www.linkedin.com/in/soriamaximilianorodrigo/" target="_blank" rel="noopener noreferrer">
    <img width="100%" src="docs/img/banner.gif" alt="Maximiliano Rodrigo Soria">
  </a>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Módulos-53-02ECB6?style=flat-square&labelColor=1A1C1F" alt="Módulos">
  <img src="https://img.shields.io/badge/Categorías-8-06C69C?style=flat-square&labelColor=1A1C1F" alt="Categorías">
  <img src="https://img.shields.io/badge/Spring_Boot-3.3.5-06C69C?style=flat-square&logo=springboot&logoColor=white&labelColor=1A1C1F" alt="Spring Boot">
  <img src="https://img.shields.io/badge/Java-21-06C69C?style=flat-square&logo=openjdk&logoColor=white&labelColor=1A1C1F" alt="Java 21">
  <img src="https://img.shields.io/badge/Docker-Compose-06C69C?style=flat-square&logo=docker&logoColor=white&labelColor=1A1C1F" alt="Docker">
</p>

# Software Architecture Lab

Colección didáctica de **53 mini-módulos autocontenidos** —uno por patrón, técnica o paradigma— para enseñar arquitectura y desarrollo backend moderno. Cada módulo es un backend **Spring Boot 3.3.5 / Java 21** que levanta con `docker compose up`, y trae README con 10 preguntas fijas, ADR, diagrama Mermaid, colección Postman y un deck de presentación con casos prácticos.

**Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)

---

## Categorías

| # | Categoría | Módulos |
|---|---|---|
| 01 | [Arquitectura](01-arquitectura/) | saga, cqrs, event-sourcing, outbox-pattern, api-gateway, backend-for-frontend, strangler-fig, hexagonal-architecture, clean-architecture |
| 02 | [Resiliencia](02-resiliencia/) | resilience4j, circuit-breaker, retry, bulkhead, rate-limiter, time-limiter, fallback, idempotencia |
| 03 | [Integración](03-integracion/) | kafka, rabbitmq, debezium, cdc, webhooks, grpc, rest-vs-graphql |
| 04 | [Persistencia](04-persistencia/) | optimistic-lock, pessimistic-lock, soft-delete, auditoria, multi-tenancy |
| 05 | [Observabilidad](05-observabilidad/) | correlation-id, opentelemetry, distributed-tracing, structured-logging, metrics, health-checks |
| 06 | [Seguridad](06-seguridad/) | oauth2, jwt, keycloak, spring-security, api-keys |
| 07 | [AOP](07-aop/) | aop-logging, aop-security, aop-cache, aop-metrics, aop-retry |
| 08 | [Paradigmas](08-paradigmas/) | imperative-procedural, object-oriented, functional, logic-rules, reactive, event-driven, concurrent, metaprogramming |

## Estructura de cada módulo

```
<modulo>/
├── backend/                 # Spring Boot 3.3.5 · Java 21 · Gradle
│   ├── src/main/java/...     # código del patrón
│   ├── src/test/java/...     # test
│   ├── build.gradle · Dockerfile · application.yml
├── docker-compose.yml       # docker compose up  →  http://localhost:8080
├── README.md                # 10 preguntas + diagrama Mermaid embebido
├── documentacion/           # ADR.md · Diagrama.mmd · deck .pptx/.pdf
└── extras/                  # postman_collection.json
```

## Cómo ejecutar un módulo

```bash
cd 02-resiliencia/circuit-breaker
docker compose up --build
```

Cada README documenta los endpoints y los `curl` de ejemplo.

## Contenido complementario

- `task.md` — temario y checklist de los 53 módulos.
- `_skills/` —