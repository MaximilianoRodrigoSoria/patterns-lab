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

# Retry — reintentar los fallos transitorios

> Módulo del *Software Architecture Lab*. Demuestra **un único concepto**: ante un fallo
> **transitorio**, reintentar unas pocas veces (con espera entre intentos) suele resolverlo sin
> molestar al usuario — siempre con un **tope** y solo sobre operaciones idempotentes.

**Categoría:** resiliencia
**Stack:** Spring Boot 3 · Resilience4j · Java 21 · Docker Compose
**Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)

> **Relación con [`circuit-breaker`](../circuit-breaker):** se combinan. Retry para fallos
> **transitorios**; el circuit breaker evita que los reintentos empeoren un fallo **sostenido**.

---

## Conceptos clave

| Término | Significado |
|---|---|
| **Fallo transitorio** | Error momentáneo que probablemente no se repita (blip de red, lock breve). |
| **max-attempts** | Cantidad máxima de intentos (el original + los reintentos). |
| **Backoff** | Espera entre intentos (fija o exponencial, idealmente con *jitter*). |
| **Idempotencia** | Requisito: reintentar no debe duplicar efectos. |

---

## 1. ¿Qué problema resuelve?

Muchos fallos en sistemas distribuidos son **transitorios**: un paquete que se pierde, un lock
que se libera enseguida, un servicio que estaba reiniciando. Fallar de inmediato ante uno de
esos errores es una mala experiencia cuando **un segundo intento** habría funcionado. El retry
reintenta automáticamente unas pocas veces con una espera entre intentos, resolviendo el
problema de forma transparente.

## 2. ¿Cuándo utilizarlo?

- Errores **transitorios** de red o de dependencias que se recuperan solas.
- Operaciones **idempotentes** (o protegidas con idempotency key).
- Cuando una espera corta entre intentos aumenta la probabilidad de éxito.
- Como primera línea, antes de abrir un circuit breaker.

## 3. ¿Cuándo NO utilizarlo?

- Errores **permanentes** (400 Bad Request, validación): reintentar no cambia nada.
- Operaciones **no idempotentes** sin protección (reintentar duplicaría efectos).
- Cuando la dependencia está **sobrecargada**: reintentar la castiga más (usar backoff + jitter + circuit breaker).

## 4. ¿Qué alternativas existen?

- **Circuit breaker** para fallos sostenidos (evita el retry infinito contra lo caído).
- **Dead-letter queue** para reintentos asíncronos y diferidos.
- **Idempotency key** para poder reintentar mutaciones con seguridad.
- **Backoff exponencial + jitter** para no sincronizar reintentos (thundering herd).

## 5. ¿Cómo funciona internamente?

```
fetch()  intento 1 → falla (transitorio) → espera 200ms
         intento 2 → falla (transitorio) → espera 200ms
         intento 3 → OK ✓        (max-attempts = 3)
   si los 3 fallan → fallback
```

El [`OrderService`](./backend/src/main/java/com/ar/laboratory/retry/OrderService.java) usa
`@Retry(name="orders", fallbackMethod="fallback")`; la config define `max-attempts` y
`wait-duration`. Diagrama en [`documentacion/Diagrama.mmd`](./documentacion/Diagrama.mmd).

## 6. Implementación paso a paso

1. Dependencias `resilience4j-spring-boot3` + `spring-boot-starter-aop`.
2. Config `resilience4j.retry.instances.orders` (max-attempts, wait-duration, retry-exceptions).
3. Anotar el método con `@Retry`.
4. Definir `fallback(Throwable)` para cuando se agotan los intentos.
5. Reintentar **solo** las excepciones adecuadas (transitorias), no todas.

## 7. Ejecución local con Docker Compose

```bash
cd patterns-lab/02-resiliencia/retry
docker compose up --build      # API en :8080

curl -X POST "localhost:8080/reset?failures=2"   # fallará 2 veces y luego OK
curl localhost:8080/fetch                          # {"result":"OK en el intento 3","totalAttempts":3}
curl -X POST "localhost:8080/reset?failures=5"    # más fallos que reintentos
curl localhost:8080/fetch                          # cae al FALLBACK
```

## 8. Ventajas y desventajas

**Ventajas**
- Resuelve fallos transitorios de forma transparente.
- Mejora la tasa de éxito percibida sin intervención.
- Simple de agregar (una anotación + config).

**Desventajas**
- Puede **duplicar efectos** si la operación no es idempotente.
- Reintentar a ciegas **castiga** a una dependencia sobrecargada.
- Suma **latencia** (esperas) y puede enmascarar un problema real.

## 9. Trade-offs

Se **gana** robustez ante errores momentáneos con muy poco código. Se **resigna** latencia (por
las esperas) y se asume el riesgo de duplicar efectos si no hay idempotencia. Reintentar es
poderoso pero peligroso a ciegas: siempre con tope, backoff+jitter y, ante fallos sostenidos,
un circuit breaker.

## 10. Referencias

- Resilience4j — *Retry*: https://resilience4j.readme.io/docs/retry
- AWS — *Timeouts, retries and backoff with jitter*: https://aws.amazon.com/builders-library/timeouts-retries-and-backoff-with-jitter/
- Microsoft — *Retry pattern* (Azure Architecture Center).
- Google SRE — *Handling Overload / retries*.

---

## Estructura de esta carpeta

```text
retry/
├── README.md · docker-compose.yml
├── backend/src/main/java/com/ar/laboratory/retry/
│   ├── RetryApplication.java
│   ├── FlakyClient.java     # falla las primeras N veces, luego OK
│   ├── OrderService.java    # @Retry + fallback
│   └── OrderController.java # /reset, /fetch
├── documentacion/  # RETRY.pptx · ADR.md · Diagrama.mmd
└── extras/postman_collection.json
```


---

<!-- diagrama-mermaid -->
## 📊 Diagrama

```mermaid
%% Retry: reintentos con espera hasta max-attempts, luego fallback
%% Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256
%% LinkedIn: https://www.linkedin.com/in/soriamaximilianorodrigo/
flowchart TD
    A[fetch] --> B[intento 1]
    B -->|falla transitoria| W1[espera 200ms]
    W1 --> C[intento 2]
    C -->|falla transitoria| W2[espera 200ms]
    W2 --> D[intento 3]
    D -->|OK| OK[respuesta]
    D -->|falla| FB[fallback]
    B -->|OK| OK
    C -->|OK| OK
    classDef ok fill:#E6F5F1,stroke:#0D9488,color:#0F2A3F;
    classDef fb fill:#FFF7ED,stroke:#F59E0B,color:#7C4A03;
    class OK ok;
    class FB fb;
```


---

<!-- deck-preview -->
## 🎞️ Presentación

<p align="center">
  <a href="documentacion/RETRY.pdf">
    <img width="70%" src="documentacion/imagenes/deck-preview.png" alt="Deck (primera slide)">
  </a>
</p>

> Deck completo (8 páginas) en [`RETRY.pdf`](documentacion/RETRY.pdf).
