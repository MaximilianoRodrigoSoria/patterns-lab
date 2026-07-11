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
  <img src="https://img.shields.io/badge/Patterns_Lab-02%C2%B7Resiliencia-02ECB6?style=flat-square&labelColor=1A1C1F" alt="Categoría">
  <img src="https://img.shields.io/badge/Postman-Collection-06C69C?style=flat-square&logo=postman&logoColor=white&labelColor=1A1C1F" alt="Postman">
  <img src="https://img.shields.io/badge/Deck-8_páginas-06C69C?style=flat-square&logo=microsoftpowerpoint&logoColor=white&labelColor=1A1C1F" alt="Deck">
</p>

# Resilience4j — la caja de herramientas de resiliencia

> Módulo del *Software Architecture Lab*. Es el **índice** de la categoría: muestra cómo
> Resilience4j **combina** los patrones sobre una misma llamada — Retry (transitorios) +
> Circuit Breaker (fallos sostenidos) + Fallback (degradación) — y linkea a cada módulo dedicado.

**Categoría:** resiliencia
**Stack:** Spring Boot 3 · Resilience4j · Java 21 · Docker Compose
**Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)

> Módulos dedicados: [`circuit-breaker`](../circuit-breaker) · [`retry`](../retry) ·
> [`rate-limiter`](../rate-limiter) · [`time-limiter`](../time-limiter) · [`bulkhead`](../bulkhead) ·
> [`fallback`](../fallback).

---

## Conceptos clave

| Patrón | Para qué sirve |
|---|---|
| **Retry** | Reintentar fallos transitorios. |
| **Circuit Breaker** | Cortar ante fallos sostenidos (fail-fast). |
| **Rate Limiter** | Limitar la tasa de llamadas. |
| **Time Limiter** | Poner un techo de tiempo. |
| **Bulkhead** | Aislar la concurrencia. |
| **Fallback** | Degradar con una respuesta alternativa. |

---

## 1. ¿Qué problema resuelve?

En un sistema distribuido los fallos son inevitables: dependencias que se caen, se ponen
lentas, se saturan. Ningún patrón alcanza solo; la resiliencia real surge de **combinarlos**.
Resilience4j es una librería liviana (funcional, sin dependencias pesadas) que provee todos
estos decoradores y permite **apilarlos** de forma declarativa con anotaciones.

## 2. ¿Cuándo utilizarlo?

- Cualquier servicio que haga **llamadas remotas** a dependencias inestables.
- Cuando se quieren varios patrones **combinados** (retry + breaker + fallback).
- En Spring Boot 3 / Java moderno (reemplazo de Hystrix, ya en mantenimiento).
- Para exponer métricas de resiliencia por Actuator/Micrometer.

## 3. ¿Cuándo NO utilizarlo?

- Apps triviales sin llamadas remotas.
- Cuando la resiliencia ya se resuelve en el **service mesh** (Istio/Envoy).
- Si sumar la librería no se justifica por el tamaño del sistema.

## 4. ¿Qué alternativas existen?

- **Netflix Hystrix** (histórico, en mantenimiento).
- **Spring Retry** (solo retry).
- **Service mesh** (Istio/Linkerd) a nivel de red.
- **Failsafe** u otras librerías de resiliencia.

## 5. ¿Cómo funciona internamente?

Los decoradores se **apilan**. Orden por defecto de los aspectos (de externo a interno):
`Retry → CircuitBreaker → RateLimiter → TimeLimiter → Bulkhead`. En este módulo:

```
Retry( CircuitBreaker( client.greet() ) )
  - CircuitBreaker (interno): lanza ante fallo o si está abierto
  - Retry (externo): reintenta; al agotar intentos → fallback (degradación)
```

Ver [`GreetService`](./backend/src/main/java/com/ar/laboratory/resilience4j/GreetService.java).
Diagrama en [`documentacion/Diagrama.mmd`](./documentacion/Diagrama.mmd).

## 6. Implementación paso a paso

1. Dependencias `resilience4j-spring-boot3` + `spring-boot-starter-aop`.
2. Configurar cada instancia en `application.yml` (retry, circuitbreaker, etc.).
3. Apilar las anotaciones sobre el método (respetando el orden de aspectos).
4. Un solo `fallbackMethod` (en el aspecto externo) para la degradación final.
5. Exponer métricas por Actuator (`/actuator/circuitbreakers`, etc.).

## 7. Ejecución local con Docker Compose

```bash
cd patterns-lab/02-resiliencia/resilience4j
docker compose up --build      # API en :8080

curl localhost:8080/greet                        # OK
curl -X POST "localhost:8080/flaky?fail=true"     # rompe la dependencia
for i in 1 2 3 4 5 6; do curl -s localhost:8080/greet; echo; done   # reintenta y degrada
curl localhost:8080/cb/state                      # el circuito termina OPEN
```

## 8. Ventajas y desventajas

**Ventajas**
- Todos los patrones en una librería liviana y funcional.
- Declarativo (anotaciones) y combinable.
- Métricas listas por Micrometer/Actuator.

**Desventajas**
- Hay que entender el **orden** de los aspectos al combinarlos.
- Muchos parámetros a afinar por instancia.
- La resiliencia a nivel app no reemplaza la de infraestructura.

## 9. Trade-offs

Se **gana** un kit completo y consistente de resiliencia. Se **resigna** simplicidad: combinar
bien los patrones (orden, umbrales, timeouts) requiere criterio. Cada módulo de esta categoría
profundiza en uno; este los muestra actuando **juntos**.

## 10. Referencias

- Resilience4j — *Getting started*: https://resilience4j.readme.io/docs/getting-started
- Resilience4j — *Spring Boot 3*: https://resilience4j.readme.io/docs/getting-started-3
- Migración desde Hystrix: https://resilience4j.readme.io/docs/comparison-to-hystrix
- Micrometer + Resilience4j metrics.

---

## Estructura de esta carpeta

```text
resilience4j/
├── README.md · docker-compose.yml
├── backend/src/main/java/com/ar/laboratory/resilience4j/
│   ├── Resilience4jApplication.java
│   ├── FlakyClient.java
│   ├── GreetService.java      # @Retry + @CircuitBreaker + fallback (apilados)
│   └── GreetController.java   # /greet, /cb/state, /flaky
├── documentacion/  # RESILIENCE4J.pptx · ADR.md · Diagrama.mmd
└── extras/postman_collection.json
```


---

<!-- diagrama-mermaid -->
## 📊 Diagrama

```mermaid
%% Resilience4j: patrones apilados sobre una misma llamada
%% Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256
%% LinkedIn: https://www.linkedin.com/in/soriamaximilianorodrigo/
flowchart LR
    C[Cliente] --> R[Retry - externo]
    R --> CB[Circuit Breaker - interno]
    CB --> M[client.greet]
    M -->|OK| OK[respuesta]
    M -->|falla| CB
    CB -->|reintentos agotados| FB[fallback degradado]
    note1["orden de aspectos:<br/>Retry &gt; CircuitBreaker &gt; RateLimiter &gt; TimeLimiter &gt; Bulkhead"]
    classDef ok fill:#E6F5F1,stroke:#0D9488,color:#0F2A3F;
    classDef fb fill:#FFF7ED,stroke:#F59E0B,color:#7C4A03;
    class OK ok;
    class FB fb;
```


---

<!-- deck-preview -->
## 🎞️ Presentación

<p align="center">
  <a href="documentacion/RESILIENCE4J.pdf">
    <img width="70%" src="documentacion/imagenes/deck-preview.png" alt="Deck (primera slide)">
  </a>
</p>

> Deck completo (8 páginas) en [`RESILIENCE4J.pdf`](documentacion/RESILIENCE4J.pdf).
