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
  <img src="https://img.shields.io/badge/Patterns_Lab-07%C2%B7AOP-02ECB6?style=flat-square&labelColor=1A1C1F" alt="Categoría">
  <img src="https://img.shields.io/badge/Postman-Collection-06C69C?style=flat-square&logo=postman&logoColor=white&labelColor=1A1C1F" alt="Postman">
  <img src="https://img.shields.io/badge/Deck-8_páginas-06C69C?style=flat-square&logo=microsoftpowerpoint&logoColor=white&labelColor=1A1C1F" alt="Deck">
</p>

# AOP · Reintentos declarativos — `@Retryable` con backoff

> Módulo del *Software Architecture Lab*. Demuestra **un único concepto**: reintentar un método
> ante un fallo transitorio con AOP. Una anotación propia `@Retryable(maxAttempts = 3)` marca el
> método y un `@Aspect` con advice `@Around` lo ejecuta en un bucle: si lanza excepción, espera un
> pequeño **backoff** y vuelve a intentar hasta agotar los intentos. El negocio no tiene ningún
> bucle de retry. La demo falla las primeras N veces y luego responde.

**Categoría:** 07 · AOP (Programación Orientada a Aspectos)
**Stack:** Spring Boot 3.3.5 · Java 21 · `spring-boot-starter-aop` (AspectJ) · Docker Compose
**Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)

---

## Conceptos clave

| Término | Significado |
|---|---|
| **Fallo transitorio** | Error temporal que suele resolverse al reintentar (timeout, 503). |
| **Advice `@Around`** | Envuelve el método y puede llamarlo varias veces (`proceed()`). |
| **Backoff** | Espera creciente entre intentos para no golpear al recurso caído. |
| **maxAttempts** | Tope de intentos; al agotarse se re-lanza el último error. |

---

## 1. ¿Qué problema resuelve?

Los fallos **transitorios** (un timeout, un 503, un lock momentáneo) suelen resolverse si se
reintenta. Escribir el bucle de reintento (contador, `catch`, `sleep`, re-lanzar) a mano en cada
método es repetitivo y fácil de hacer mal. AOP permite escribir la política de reintento **una
sola vez** en un aspecto y aplicarla con `@Retryable(maxAttempts = 3)`, dejando el negocio
enfocado en su lógica y la resiliencia como una preocupación transversal.

## 2. ¿Cuándo utilizarlo?

- Operaciones sujetas a **fallos transitorios** (llamadas de red, I/O, recursos ocupados).
- Cuando el reintento con backoff mejora la tasa de éxito sin acción del usuario.
- Para uniformar la política de reintentos en muchos métodos.
- Combinado con timeouts y *circuit breakers* en una estrategia de resiliencia.

## 3. ¿Cuándo NO utilizarlo?

- Operaciones **no idempotentes** sin protección (reintentar podría duplicar efectos, ej. cobros).
- Errores **permanentes** (400, validación): reintentar no cambia el resultado y gasta recursos.
- Cuando el reintento amplifica una sobrecarga (*retry storm*) — necesitás jitter/circuit breaker.
- Si ya usás Spring Retry o Resilience4j (mejor apoyarse en ellos).

## 4. ¿Qué alternativas existen?

- **Spring Retry** (`@Retryable`/`@Recover`, backoff, políticas) — producción.
- **Resilience4j Retry** (con circuit breaker, rate limiter, bulkhead) — ver `08-resiliencia`.
- **Reintento manual** con bucle + backoff (lo que este patrón encapsula).
- **Colas con reintentos/DLQ** para asincronía (Kafka/RabbitMQ).

## 5. ¿Cómo funciona internamente?

```
charge("PAY-1", failTimes=2) ──► Proxy Spring AOP
        │
        ├─ @Around RetryAspect.retry(maxAttempts=3, backoff=200ms)
        │     intento 1: proceed() → throw  → espera 200ms
        │     intento 2: proceed() → throw  → espera 400ms   (backoff * intento)
        │     intento 3: proceed() → OK     → return receipt
        │     (si el 3º también fallara → re-lanza el último error → 500)
```

El [`RetryAspect`](./backend/src/main/java/com/ar/laboratory/aopretry/shared/RetryAspect.java)
ejecuta el método en un bucle `for` hasta `maxAttempts`, con backoff lineal, y registra cada
intento en el [`RetryLog`](./backend/src/main/java/com/ar/laboratory/aopretry/shared/RetryLog.java)
(visible en `GET /api/v1/retry-log`). El
[`PaymentService`](./backend/src/main/java/com/ar/laboratory/aopretry/example/PaymentService.java)
falla las primeras `failTimes` llamadas y luego aprueba. Diagrama en
[`documentacion/Diagrama.mmd`](./documentacion/Diagrama.mmd).

## 6. Implementación paso a paso

1. Agregar `spring-boot-starter-aop`.
2. Crear la anotación `@Retryable(int maxAttempts, long backoffMillis)` con `@Retention(RUNTIME)`.
3. Escribir el `@Aspect` con `@Around("@annotation(retryable)")`.
4. Ejecutar `proceed()` dentro de un bucle; ante excepción, `sleep(backoff * intento)` y reintentar.
5. Al agotar los intentos, re-lanzar la última excepción.
6. Anotar el método inestable con `@Retryable` y registrar los intentos.

## 7. Ejecución local con Docker Compose

```bash
cd patterns-lab/07-aop/aop-retry
docker compose up --build      # API en :8080

# Falla 2 veces y aprueba al 3er intento (dentro de maxAttempts=3)
curl -i -X POST "localhost:8080/api/v1/payments/PAY-1?failTimes=2"    # 200 APPROVED (attempt 3)

# Falla 5 veces: agota los 3 intentos y devuelve 500
curl -i -X POST "localhost:8080/api/v1/payments/PAY-2?failTimes=5"    # 500

curl localhost:8080/api/v1/retry-log    # traza de todos los intentos (OK/FAIL por intento)
```

## 8. Ventajas y desventajas

**Ventajas**
- Resiliencia ante fallos transitorios **sin ensuciar** el negocio.
- Política de reintento **centralizada** y declarativa.
- Backoff configurable por anotación.
- Traza de intentos para observar el comportamiento.

**Desventajas**
- Peligroso con operaciones **no idempotentes** (duplicación de efectos).
- Reintentar errores permanentes desperdicia recursos.
- Sin *jitter* ni circuit breaker: riesgo de *retry storm*.
- El backoff bloquea el hilo (sin reintento asíncrono).

## 9. Trade-offs

Se **gana** resiliencia y limpieza; se **resigna** control fino (jitter, clasificación de
excepciones, integración con circuit breaker) y se asume el riesgo de reintentar lo no idempotente.
Regla práctica: para *demostrar el mecanismo* AOP, este aspecto alcanza; para **producción**,
Spring Retry o Resilience4j, siempre con idempotencia y circuit breaker.

## 10. Referencias

- Spring AOP: https://docs.spring.io/spring-framework/reference/core/aop.html
- Spring Retry: https://github.com/spring-projects/spring-retry
- Resilience4j — Retry: https://resilience4j.readme.io/docs/retry

---

## Estructura de esta carpeta

```text
aop-retry/
├── README.md · docker-compose.yml
├── backend/
│   └── src/main/java/com/ar/laboratory/aopretry/
│       ├── AopRetryApplication.java
│       ├── shared/   # Retryable · RetryAspect · RetryLog · RetryProperties
│       └── example/  # PaymentController · PaymentService · PaymentReceipt
├── documentacion/  # AOP-RETRY.pptx · ADR.md · Diagrama.mmd
└── extras/postman_collection.json
```


---

<!-- diagrama-mermaid -->
## 📊 Diagrama

```mermaid
%% Flujo del aspecto de reintentos (@Retryable, advice @Around)
%% Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256
%% LinkedIn: https://www.linkedin.com/in/soriamaximilianorodrigo/
flowchart TD
    A["Cliente<br/>POST /payments/PAY-1?failTimes=2"] --> B["Proxy Spring AOP"]
    B --> C{"Join point:<br/>metodo con @Retryable"}
    C --> D["@Around RetryAspect.retry()<br/>maxAttempts=3, backoff=200ms"]
    D --> E["intento n: proceed()"]
    E --> F{"lanzo excepcion?"}
    F -- No --> G["return resultado<br/>RetryLog: OK (intento n)"]
    F -- "Si y n < max" --> H["sleep(backoff * n)<br/>RetryLog: FAIL (intento n)"]
    H --> E
    F -- "Si y n == max" --> I["re-lanza el ultimo error<br/>HTTP 500"]

    classDef c fill:#0F2A3F,stroke:#14B8A6,color:#fff;
    class A,B,C,D,E,F,G,H,I c;
```


---

<!-- deck-preview -->
## 🎞️ Presentación

<p align="center">
  <a href="documentacion/AOP-RETRY.pdf">
    <img width="70%" src="documentacion/imagenes/deck-preview.png" alt="Deck (primera slide)">
  </a>
</p>

> Deck completo (8 páginas) en [`AOP-RETRY.pdf`](documentacion/AOP-RETRY.pdf).
