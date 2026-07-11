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

# Rate Limiter — cuánto tráfico dejás pasar

> Módulo del *Software Architecture Lab*. Demuestra **un único concepto**: limitar cuántas
> llamadas se permiten por ventana de tiempo, para proteger un recurso de la sobrecarga y
> repartir la capacidad de forma justa.

**Categoría:** resiliencia
**Stack:** Spring Boot 3 · Resilience4j · Java 21 · Docker Compose
**Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)

> **Relación con [`bulkhead`](../bulkhead):** el rate limiter acota llamadas **por tiempo**; el
> bulkhead acota llamadas **concurrentes**. Ambos protegen de la sobrecarga, por ejes distintos.

---

## Conceptos clave

| Término | Significado |
|---|---|
| **Rate limiter** | Permite hasta N llamadas por ventana; el resto se rechaza o espera. |
| **limit-for-period** | Cuántas llamadas se permiten por ventana. |
| **limit-refresh-period** | Duración de la ventana (se renueva el cupo). |
| **429 / RequestNotPermitted** | La respuesta cuando se superó el límite. |

---

## 1. ¿Qué problema resuelve?

Un recurso (una API, una base, un servicio de terceros) tiene una capacidad finita. Sin control,
un cliente abusivo o un pico de tráfico lo saturan y afectan a todos. El rate limiter fija un
**presupuesto de llamadas por ventana**: mientras haya cupo, pasan; cuando se agota, las
llamadas extra se **rechazan** (o esperan) hasta la próxima ventana. Protege la estabilidad y
garantiza un reparto justo de la capacidad.

## 2. ¿Cuándo utilizarlo?

- **Proteger** un recurso limitado (API propia, dependencia de terceros con cuota).
- Imponer **cuotas** por cliente/API key (fair use, planes).
- Amortiguar **picos** de tráfico y prevenir abuso/DoS básico.
- Respetar el **rate limit de un proveedor** aguas arriba.

## 3. ¿Cuándo NO utilizarlo?

- Recursos con capacidad **abundante** y sin riesgo de abuso.
- Cuando el problema real es la **concurrencia** (usar bulkhead) o la **latencia** (time limiter).
- Operaciones internas de bajísimo volumen.

## 4. ¿Qué alternativas existen?

- **Bulkhead**: limitar concurrencia en vez de tasa.
- **API Gateway / Nginx / Envoy**: rate limiting en el borde (por IP, API key).
- **Token bucket / leaky bucket**: algoritmos clásicos (Resilience4j usa una variante).
- **Cuotas en el proveedor** o colas para suavizar el ritmo.

## 5. ¿Cómo funciona internamente?

```
ventana de 1s, cupo = 3
  req 1 ✓   req 2 ✓   req 3 ✓   req 4 ✗ (RATE_LIMITED)   req 5 ✗
  ── se renueva la ventana ──
  req 6 ✓   ...
```

El [`QuoteService`](./backend/src/main/java/com/ar/laboratory/ratelimiter/QuoteService.java) usa
`@RateLimiter(name="quotes", fallbackMethod="fallback")`; con `timeout-duration: 0`, al pasarse
el cupo rechaza de inmediato. Diagrama en [`documentacion/Diagrama.mmd`](./documentacion/Diagrama.mmd).

## 6. Implementación paso a paso

1. Dependencias `resilience4j-spring-boot3` + `spring-boot-starter-aop`.
2. Config `resilience4j.ratelimiter.instances.quotes` (limit-for-period, refresh, timeout).
3. Anotar el método con `@RateLimiter`.
4. Definir `fallback(Throwable)` (idealmente devolver 429 + `Retry-After`).
5. En producción, combinar con rate limiting en el gateway (por cliente/IP).

## 7. Ejecución local con Docker Compose

```bash
cd patterns-lab/02-resiliencia/rate-limiter
docker compose up --build      # API en :8080

for i in $(seq 1 6); do curl -s localhost:8080/quote; echo; done
# las primeras 3 dan cotización; las siguientes: RATE_LIMITED
```

## 8. Ventajas y desventajas

**Ventajas**
- Protege recursos de la sobrecarga y del abuso.
- Reparto justo de la capacidad; cuotas por cliente.
- Simple de agregar y de ajustar (config).

**Desventajas**
- Mal calibrado, rechaza tráfico legítimo (falsos positivos).
- Rate limiting **distribuido** requiere estado compartido (ej. Redis).
- No resuelve concurrencia ni latencia (otros patrones).

## 9. Trade-offs

Se **gana** estabilidad y control del consumo. Se **resigna** dejar pasar todo: algunas
requests reciben 429 cuando se supera el cupo. El desafío es elegir bien los límites y, en
sistemas distribuidos, coordinar el conteo entre instancias.

## 10. Referencias

- Resilience4j — *RateLimiter*: https://resilience4j.readme.io/docs/ratelimiter
- Stripe — *Rate limiters*: https://stripe.com/blog/rate-limiters
- Cloudflare — *How we built rate limiting*.
- Microsoft — *Rate Limiting pattern* (Azure Architecture Center).

---

## Estructura de esta carpeta

```text
rate-limiter/
├── README.md · docker-compose.yml
├── backend/src/main/java/com/ar/laboratory/ratelimiter/
│   ├── RateLimiterApplication.java
│   ├── QuoteService.java     # @RateLimiter + fallback
│   └── QuoteController.java  # /quote
├── documentacion/  # RATE-LIMITER.pptx · ADR.md · Diagrama.mmd
└── extras/postman_collection.json
```


---

<!-- diagrama-mermaid -->
## 📊 Diagrama

```mermaid
%% Rate Limiter: cupo por ventana de tiempo
%% Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256
%% LinkedIn: https://www.linkedin.com/in/soriamaximilianorodrigo/
flowchart LR
    R1[req 1 OK] --> R2[req 2 OK] --> R3[req 3 OK] --> R4[req 4 RATE_LIMITED] --> R5[req 5 RATE_LIMITED]
    R5 -.se renueva la ventana 1s.-> R6[req 6 OK]
    classDef ok fill:#E6F5F1,stroke:#0D9488,color:#0F2A3F;
    classDef no fill:#FDE7EC,stroke:#E11D48,color:#7F1D1D;
    class R1,R2,R3,R6 ok;
    class R4,R5 no;
```


---

<!-- deck-preview -->
## 🎞️ Presentación

<p align="center">
  <a href="documentacion/RATE-LIMITER.pdf">
    <img width="70%" src="documentacion/imagenes/deck-preview.png" alt="Deck (primera slide)">
  </a>
</p>

> Deck completo (8 páginas) en [`RATE-LIMITER.pdf`](documentacion/RATE-LIMITER.pdf).
