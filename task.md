# Software Architecture Lab — Plan de Trabajo (`task.md`)

> Estado global: **FASE 0 — Planificación**. Solo estructura de carpetas creada.
> No hay código ni documentación de patrones todavía. Este archivo es la fuente
> de verdad del plan; se actualiza a medida que avanzamos.

---

## 1. Objetivo del proyecto

Crear una colección de **mini proyectos autocontenidos**, desarrollados con
Spring Boot, React y Docker Compose, diseñados para demostrar de forma práctica
patrones de arquitectura, patrones de diseño y herramientas del desarrollo
moderno de software. Cada ejemplo debe ser **simple, ejecutable y enfocado en un
único concepto**, permitiendo comprender su propósito, funcionamiento, ventajas,
desventajas y casos de uso sin la complejidad de una aplicación empresarial
completa.

La idea central: que este repositorio funcione como un **"Software Architecture
Lab"**, una biblioteca de laboratorios independientes donde cada carpeta es una
unidad de aprendizaje completa. Un desarrollador debería poder entrar a cualquier
patrón, leer una breve explicación, levantar el entorno con un `docker compose up`,
explorar el código y contar además con una presentación y documentación listas
para estudiar, enseñar o usar como referencia en proyectos reales.

## 2. Objetivos específicos

- Construir ejemplos mínimos pero funcionales ("Minimal Reproducible Projects").
- Explicar **un único concepto por proyecto** para evitar ruido técnico.
- Proveer un entorno listo para ejecutar mediante Docker Compose.
- Acompañar cada implementación con documentación técnica y material de capacitación.
- Facilitar el aprendizaje para desarrolladores junior y senior mediante ejemplos reales.
- Servir como repositorio de referencia para consultas futuras.

## 3. Decisiones de arranque (definidas)

| Decisión | Valor |
|---|---|
| Alcance del primer incremento | Solo generar carpetas + este plan. Planificar antes de codear. |
| Patrón piloto (plantilla de referencia) | **Saga** |
| `spring-cloud-demo` existente | **Base técnica**: se toma su `docker-compose.yml` y convenciones como punto de partida y se evoluciona hacia el módulo `01-arquitectura/api-gateway`. |
| Plantilla de `backend/` | **`base-api`** (Spring Boot 4 · Java 21 · hexagonal + ArchUnit · calidad · observabilidad · resiliencia). Reemplaza al backend genérico del `_template`. |
| Plantilla de `frontend/` | **`base-bo`** (React 18 · TS strict · Vite · TanStack Query · Tailwind/Radix). Ya consume `base-api` (misma paginación, formato de error y JWT). |
| Idioma de documentación | Español (técnico, formal). |

## 4. Estructura del repositorio

```text
patterns-lab/
├── README.md                 # Índice del lab y cómo está organizado
├── task.md                   # Este plan
├── _template/                # Plantilla de módulo (estructura estándar + 10 preguntas)
│   ├── README.md
│   ├── backend/
│   ├── frontend/
│   ├── documentacion/
│   │   └── imagenes/
│   └── extras/
├── 01-arquitectura/
│   ├── saga/                 # PILOTO — estructura interna completa
│   │   ├── backend/
│   │   ├── frontend/
│   │   ├── documentacion/imagenes/
│   │   └── extras/
│   ├── cqrs/  event-sourcing/  outbox-pattern/  api-gateway/
│   ├── backend-for-frontend/  strangler-fig/
│   ├── hexagonal-architecture/  clean-architecture/
├── 02-resiliencia/           # resilience4j, circuit-breaker, retry, bulkhead,
│                             # rate-limiter, time-limiter, fallback, idempotencia
├── 03-integracion/           # kafka, rabbitmq, debezium, cdc, webhooks, grpc,
│                             # rest-vs-graphql
├── 04-persistencia/          # optimistic-lock, pessimistic-lock, soft-delete,
│                             # auditoria, multi-tenancy
├── 05-observabilidad/        # correlation-id, opentelemetry, distributed-tracing,
│                             # structured-logging, metrics, health-checks
├── 06-seguridad/             # oauth2, jwt, keycloak, spring-security, api-keys
├── 07-aop/                   # aop-logging (commonLogging), aop-security, aop-cache,
│                             # aop-metrics, aop-retry
└── 08-paradigmas/            # imperative-procedural, object-oriented, functional,
                              # logic-rules, reactive, event-driven, concurrent,
                              # metaprogramming
```

Cada patrón cuelga de una **categoría numerada** para mantener el orden de lectura.
El piloto `saga` y `_template` tienen la estructura interna completa; el resto son
carpetas vacías (`.gitkeep`) hasta que se planifiquen en detalle.

## 4.b Plantillas base de referencia

En vez del `backend/` y `frontend/` genéricos, cada módulo parte de dos plantillas
reales ya indexadas en `patterns-lab/ecosystem/context/base-referencia/`:

- **`base-api`** → plantilla de `backend/`. Trae resueltos los aspectos
  transversales (arquitectura hexagonal verificada con ArchUnit, Spotless/Checkstyle/
  PMD/SpotBugs, JaCoCo 70%, Micrometer/Prometheus/Grafana, Resilience4j, Redis,
  PostgreSQL+Flyway, JWT, OpenAPI, Docker multi-stage, manifiestos k8s). Es la
  columna vertebral: la mayoría de los patrones del lab viven en el backend.
- **`base-bo`** → plantilla de `frontend/`. Backoffice React que ya consume
  `base-api`. Se usa cuando el patrón necesita UI. Pendiente: reforzar su cobertura
  de tests si se adopta como plantilla estándar.

**Guías de uso al crear un módulo:**
1. Copiar `base-api` a `<patron>/backend/`, renombrar el paquete
   `com.ar.laboratory.baseapi` y reemplazar el módulo `example` por el dominio del patrón.
2. Si necesita UI, copiar `base-bo` a `<patron>/frontend/` y crear el feature.
3. Para patrones simples, evaluar una variante "slim" de `base-api` (sin todo el peso
   de observabilidad/k8s) para no opacar el concepto que se quiere enseñar.
4. Ojo con **Spring Boot 4** (muy reciente): puede chocar con librerías del ecosistema
   en algunos patrones; validar compatibilidad por módulo.

## 5. Estructura estándar de cada módulo

```text
<patron>/
├── README.md                 # Explicación + respuestas a las 10 preguntas
├── backend/                  # Spring Boot
├── frontend/                 # React (cuando aplique)
├── docker-compose.yml        # Levanta el ejemplo completo
├── documentacion/
│   ├── <Patron>.pdf
│   ├── <Patron>.pptx
│   ├── ADR.md
│   ├── Diagrama.mmd          # Mermaid
│   └── imagenes/
└── extras/
    └── postman_collection.json
```

## 6. Las 10 preguntas que responde cada módulo

Todo módulo, en su `README.md` y su documentación, responde **siempre las mismas
preguntas**:

1. ¿Qué problema resuelve?
2. ¿Cuándo utilizarlo?
3. ¿Cuándo **NO** utilizarlo?
4. ¿Qué alternativas existen?
5. ¿Cómo funciona internamente?
6. Implementación paso a paso.
7. Ejecución local con Docker Compose.
8. Ventajas y desventajas.
9. Trade-offs.
10. Referencias.

## 7. Tecnologías objetivo

| Capa | Tecnologías |
|---|---|
| Backend | Spring Boot (Java 17) |
| Frontend | React |
| Infraestructura | Docker Compose |
| Base de datos | PostgreSQL, Redis, MongoDB (según corresponda) |
| Mensajería | Kafka o RabbitMQ (cuando el patrón lo requiera) |
| Observabilidad | Prometheus, Grafana, Zipkin/Tempo (según el caso) |
| Testing | JUnit, Testcontainers, Playwright (cuando aplique) |

## 8. Catálogo de módulos (checklist)

Estado: `[ ]` pendiente · `[~]` en progreso · `[x]` completo · `(base)` reutiliza `spring-cloud-demo`.

### 01 · Patrones de arquitectura
- [x] saga  **← piloto / plantilla de referencia** ✅ implementado (backend orquestado + compensaciones + Docker + deck + ADR)
- [x] cqrs ✅ implementado (write/read model + proyección por eventos + Docker + deck + ADR)
- [x] event-sourcing ✅ implementado (event store append-only + replay + time-travel + Docker + deck + ADR)
- [x] outbox-pattern ✅ implementado (JPA+H2 misma tx + relay @Scheduled + at-least-once + Docker + deck + ADR)
- [x] api-gateway ✅ implementado (gateway proxy + routing + auth de borde + Docker + deck + ADR)
- [x] backend-for-frontend ✅ implementado (BFF agrega 3 servicios + respuesta a medida + Docker + deck + ADR)
- [x] strangler-fig ✅ implementado (fachada + router de migración + cutover en caliente + Docker + deck + ADR)
- [x] hexagonal-architecture ✅ implementado (ports & adapters, dominio sin framework + Docker + deck + ADR)
- [x] clean-architecture ✅ implementado (dependency rule + interactor/boundaries/presenter + Docker + deck + ADR)

### 02 · Resiliencia
- [x] resilience4j ✅ implementado (overview: retry + circuit breaker + fallback apilados + Docker + deck)
- [x] circuit-breaker ✅ implementado (Resilience4j @CircuitBreaker + estados + fallback + Docker + deck)
- [x] retry ✅ implementado (Resilience4j @Retry + backoff + fallback + Docker + deck)
- [x] bulkhead ✅ implementado (Resilience4j @Bulkhead + aislamiento de concurrencia + Docker + deck)
- [x] rate-limiter ✅ implementado (Resilience4j @RateLimiter + cuota por ventana + Docker + deck)
- [x] time-limiter ✅ implementado (Resilience4j @TimeLimiter + CompletableFuture + Docker + deck)
- [x] fallback ✅ implementado (degradación por niveles personalized→cache→static + Docker + deck)
- [x] idempotencia ✅ implementado (Idempotency-Key + deduplicación sin doble cobro + Docker + deck)

### 03 · Integración
- [x] kafka ✅ implementado (topic-log append-only + offset + productor/consumidor + Docker + deck)
- [x] rabbitmq ✅ implementado (exchange/binding/routing key/queue + dequeue al consumir + Docker + deck)
- [x] debezium ✅ implementado (conector CDC simulado + envelope op/before/after + Docker + deck)
- [x] cdc ✅ implementado (log de transacciones simulado + eventos de cambio LSN + Docker + deck)
- [x] webhooks ✅ implementado (emisor+receptor con firma HMAC-SHA256 + verificación + Docker + deck)
- [x] grpc ✅ implementado (contract-first .proto + stub unary/streaming + Docker + deck)
- [x] rest-vs-graphql ✅ implementado (REST forma fija vs GraphQL-style field selection + Docker + deck)

### 04 · Persistencia
- [x] optimistic-lock ✅ implementado (JPA @Version + 409 en conflicto de versión + H2 + Docker + deck)
- [x] pessimistic-lock ✅ implementado (@Lock PESSIMISTIC_WRITE / SELECT FOR UPDATE + test 8 hilos + Docker + deck)
- [x] soft-delete ✅ implementado (@SQLDelete + @SQLRestriction, borrado lógico + query nativa + Docker + deck)
- [x] auditoria ✅ implementado (JPA Auditing @CreatedDate/@CreatedBy + AuditorAware + Docker + deck)
- [x] multi-tenancy ✅ implementado (discriminador tenant_id + TenantContext por X-Tenant-ID + Docker + deck)

### 05 · Observabilidad
- [x] correlation-id — id por request con MDC + propagación downstream ✅ implementado (backend + Docker + deck + ADR)
- [x] opentelemetry ✅ implementado (Tracer en memoria + spans traceId/spanId/parent + Docker + deck)
- [x] distributed-tracing ✅ implementado (propagación de traceId entre 2 servicios + trace ensamblado + Docker + deck)
- [x] structured-logging ✅ implementado (logback JSON + MDC traceId/userId + Docker + deck)
- [x] metrics ✅ implementado (Micrometer counter/timer/gauge + /actuator/prometheus + Docker + deck)
- [x] health-checks ✅ implementado (HealthIndicator custom + liveness/readiness probes + Docker + deck)

### 06 · Seguridad
- [x] oauth2 ✅ implementado (token endpoint client_credentials → JWT + recurso protegido + Docker + deck)
- [x] jwt ✅ implementado (login + verificación HMAC-SHA256 con filtro en /me + Docker + deck)
- [x] keycloak ✅ implementado (Resource Server + issuer-uri + compose con Keycloak 25 + roles + deck)
- [x] spring-security ✅ implementado (SecurityFilterChain + users in-memory + HTTP Basic + roles + deck)
- [x] api-keys ✅ implementado (filtro X-API-Key contra store + 401 sin key válida + Docker + deck)

### 07 · AOP (Programación Orientada a Aspectos)
- [x] aop-logging — AOP (commonLogging: request/response/exception) ✅ implementado (backend + Docker + deck + ADR)
- [x] aop-security — control de acceso por aspecto (@RequiresRole) ✅ implementado (@Before + ThreadLocal rol + 403 + Docker + deck)
- [x] aop-cache — caché de métodos por aspecto ✅ implementado (@Cacheable + @Around + ConcurrentHashMap + hit/miss + Docker + deck)
- [x] aop-metrics — métricas/timing por aspecto ✅ implementado (@Timed + @Around + registry + /metrics-aop + Docker + deck)
- [x] aop-retry — reintentos declarativos por aspecto ✅ implementado (@Retryable + @Around + backoff + Docker + deck)

### 08 · Paradigmas de Programación
- [x] imperative-procedural ✅ implementado (procedimientos + for + estado mutable; total de carrito + Docker + deck)
- [x] object-oriented ✅ implementado (encapsulamiento/herencia/polimorfismo; jerarquía Discount + Docker + deck)
- [x] functional ✅ implementado (funciones puras + inmutabilidad + stream/reduce + composición + Docker + deck)
- [x] logic-rules ✅ implementado (motor de reglas forward-chaining, hechos+reglas declarativas + Docker + deck)
- [x] reactive ✅ implementado (WebFlux + Reactor Mono/Flux + backpressure/SSE + Docker + deck)
- [x] event-driven ✅ implementado (ApplicationEventPublisher + @EventListener desacoplados + @Async + Docker + deck)
- [x] concurrent ✅ implementado (CompletableFuture + virtual threads Java 21 + race demo + Docker + deck)
- [x] metaprogramming ✅ implementado (reflection + anotación @Describe runtime + introspección dinámica + Docker + deck)

**Total: 53 módulos** en 8 categorías.

## 9. Convenciones

- **Naming de carpetas**: `kebab-case`, en inglés técnico (`circuit-breaker`,
  `event-sourcing`). Categorías con prefijo numérico (`01-arquitectura`).
- **Un concepto por módulo**: si un ejemplo necesita otro patrón, se referencia,
  no se reimplementa.
- **Ejecutable siempre**: `docker compose up` debe levantar el módulo sin pasos
  manuales adicionales; puertos documentados en el README del módulo.
- **Documentación bilingüe de artefactos**: código y comentarios en inglés donde
  sea idiomático; explicaciones y docs en español.
- **ADR por módulo**: cada patrón registra al menos un ADR con la decisión central.
- **Diagramas en Mermaid** (`.mmd`) versionables + export a imagen en `documentacion/imagenes/`.

## 10. Definición de "hecho" (DoD) por módulo

Un módulo se considera completo cuando:

1. El backend (y frontend si aplica) compila y corre.
2. `docker compose up` levanta el ejemplo end-to-end.
3. El `README.md` responde las 10 preguntas.
4. Existe `documentacion/` con ADR, diagrama Mermaid y deck (PPTX/PDF).
5. Hay `extras/postman_collection.json` (o equivalente) para probar la API.
6. Está tildado en el checklist de la sección 8.

## 11. Roadmap por fases

- **Fase 0 — Planificación** *(actual)*: estructura de carpetas + este plan. ✅
- **Fase 1 — Plantilla y piloto**: definir `_template` completo y planificar/implementar
  **Saga** end-to-end como referencia (backend, frontend, compose, docs, deck).
- **Fase 2 — Base reutilizada**: evolucionar `spring-cloud-demo` hacia
  `01-arquitectura/api-gateway` con el formato estándar.
- **Fase 3 — Resiliencia**: circuit-breaker, retry, resilience4j (comparten stack).
- **Fase 4 — Integración**: kafka, rabbitmq, outbox, cdc/debezium.
- **Fase 5+ — Resto**: persistencia, observabilidad, seguridad, y cierre de arquitectura.

Orden sujeto a revisión al cerrar cada fase.

## 12. Estado actual y próximos pasos

**Hecho en esta sesión**
- Árbol de carpetas de `patterns-lab/` creado (6 categorías, 42 módulos + `_template`).
- Estructura interna completa para el piloto `saga` y para `_template`.
- Este `task.md` y el `README.md` raíz + plantilla de módulo.

**Próximo paso propuesto (a confirmar)**
- Planificar Saga en detalle: escenario de negocio mínimo, servicios involucrados,
  orquestación vs coreografía, mensajería (Kafka/RabbitMQ), y compensaciones —
  antes de escribir una sola línea de código.
