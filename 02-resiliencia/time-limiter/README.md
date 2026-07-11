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

# Time Limiter — ponerle un límite de tiempo a lo lento

> Módulo del *Software Architecture Lab*. Demuestra **un único concepto**: acotar cuánto se
> espera por una operación; si no responde dentro del timeout, se cancela y se cae a un
> fallback, en vez de dejar al llamador colgado.

**Categoría:** resiliencia
**Stack:** Spring Boot 3 · Resilience4j · Java 21 (CompletableFuture) · Docker Compose
**Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)

> **Relación con [`circuit-breaker`](../circuit-breaker):** el time limiter corta la llamada
> lenta; el circuit breaker, ante muchas llamadas lentas/fallidas, abre el circuito.

---

## Conceptos clave

| Término | Significado |
|---|---|
| **Time limiter** | Límite máximo de tiempo para una operación. |
| **timeout-duration** | Cuánto se espera antes de cancelar. |
| **cancel-running-future** | Si además se cancela la tarea que quedó corriendo. |
| **Fail-fast** | Devolver rápido en vez de colgarse esperando. |

---

## 1. ¿Qué problema resuelve?

Una dependencia lenta es a veces **peor** que una caída: mantiene hilos y conexiones ocupados
esperando, agota los pools y frena a todo el sistema. El time limiter fija un **techo de
espera**: si la operación no responde a tiempo, se corta y se devuelve un fallback, liberando
recursos y dándole una respuesta rápida (aunque degradada) al usuario.

## 2. ¿Cuándo utilizarlo?

- Llamadas a dependencias que pueden **colgarse o ponerse lentas**.
- Endpoints con **SLA de latencia**: mejor una respuesta degradada que una eterna.
- Junto a retry, circuit breaker y bulkhead como set de resiliencia.
- Operaciones asíncronas donde se puede cancelar la tarea.

## 3. ¿Cuándo NO utilizarlo?

- Operaciones que **deben** completarse aunque tarden (batch, reportes largos).
- Cuando cancelar deja el sistema en un **estado inconsistente** sin compensación.
- Procesos internos rápidos y deterministas.

## 4. ¿Qué alternativas existen?

- **Timeouts del cliente HTTP/DB** (a nivel de conexión y lectura): primera línea, más simple.
- **Circuit breaker** para cortar ante lentitud sostenida.
- **Bulkhead** para que las llamadas lentas no monopolicen todos los hilos.
- **Deadlines propagados** (gRPC deadline) de punta a punta.

## 5. ¿Cómo funciona internamente?

```
call(ms):  arranca la tarea async
   ├─ responde en < 1s  → OK
   └─ pasa 1s sin respuesta → se cancela → fallback "TIMEOUT"
```

El [`SlowService`](./backend/src/main/java/com/ar/laboratory/timelimiter/SlowService.java) usa
`@TimeLimiter(name="slow", fallbackMethod="fallback")` sobre un método que devuelve
`CompletableFuture`. Diagrama en [`documentacion/Diagrama.mmd`](./documentacion/Diagrama.mmd).

## 6. Implementación paso a paso

1. Dependencias `resilience4j-spring-boot3` + `spring-boot-starter-aop`.
2. Config `resilience4j.timelimiter.instances.slow` (timeout-duration, cancel-running-future).
3. Método que devuelve `CompletableFuture`, anotado con `@TimeLimiter`.
4. Fallback (que también devuelve `CompletableFuture`).
5. Complementar con timeouts del cliente HTTP/DB por debajo.

## 7. Ejecución local con Docker Compose

```bash
cd patterns-lab/02-resiliencia/time-limiter
docker compose up --build      # API en :8080

curl "localhost:8080/slow?ms=300"    # OK en 300ms
curl "localhost:8080/slow?ms=1500"   # TIMEOUT (excede 1s)
```

## 8. Ventajas y desventajas

**Ventajas**
- Libera hilos/conexiones que quedarían esperando.
- Respeta SLAs de latencia; fail-fast en vez de colgarse.
- Combinable con circuit breaker, retry y bulkhead.

**Desventajas**
- Cancelar puede dejar trabajo a medias (cuidado con la consistencia).
- Timeout muy bajo corta operaciones legítimas.
- Requiere modelar la operación como cancelable (async).

## 9. Trade-offs

Se **gana** control de la latencia y liberación de recursos ante dependencias lentas. Se
**resigna** completitud: algunas operaciones se cortan antes de terminar y hay que manejar ese
caso (fallback/compensación). Elegir bien el timeout es la clave.

## 10. Referencias

- Resilience4j — *TimeLimiter*: https://resilience4j.readme.io/docs/timeout
- AWS — *Timeouts, retries and backoff*: https://aws.amazon.com/builders-library/timeouts-retries-and-backoff-with-jitter/
- gRPC — *Deadlines*: https://grpc.io/docs/guides/deadlines/
- Michael Nygard — *Release It!*

---

## Estructura de esta carpeta

```text
time-limiter/
├── README.md · docker-compose.yml
├── backend/src/main/java/com/ar/laboratory/timelimiter/
│   ├── TimeLimiterApplication.java
│   ├── SlowService.java      # @TimeLimiter sobre CompletableFuture + fallback
│   └── SlowController.java   # /slow?ms=
├── documentacion/  # TIME-LIMITER.pptx · ADR.md · Diagrama.mmd
└── extras/postman_collection.json
```


---

<!-- diagrama-mermaid -->
## 📊 Diagrama

```mermaid
%% Time Limiter: techo de espera; si excede, se cancela y va al fallback
%% Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256
%% LinkedIn: https://www.linkedin.com/in/soriamaximilianorodrigo/
flowchart TD
    A[call ms] --> B{responde en < 1s?}
    B -->|si| OK[OK en ms]
    B -->|no, pasa 1s| C[cancelar tarea]
    C --> FB[fallback TIMEOUT]
    classDef ok fill:#E6F5F1,stroke:#0D9488,color:#0F2A3F;
    classDef fb fill:#FFF7ED,stroke:#F59E0B,color:#7C4A03;
    class OK ok;
    class FB fb;
```


---

<!-- deck-preview -->
## 🎞️ Presentación

<p align="center">
  <a href="documentacion/TIME-LIMITER.pdf">
    <img width="70%" src="documentacion/imagenes/deck-preview.png" alt="Deck (primera slide)">
  </a>
</p>

> Deck completo (8 páginas) en [`TIME-LIMITER.pdf`](documentacion/TIME-LIMITER.pdf).
