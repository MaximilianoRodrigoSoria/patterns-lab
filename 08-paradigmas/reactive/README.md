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
  <img src="https://img.shields.io/badge/Patterns_Lab-08%C2%B7Paradigmas-02ECB6?style=flat-square&labelColor=1A1C1F" alt="Categoría">
  <img src="https://img.shields.io/badge/Postman-Collection-06C69C?style=flat-square&logo=postman&logoColor=white&labelColor=1A1C1F" alt="Postman">
  <img src="https://img.shields.io/badge/Deck-8_páginas-06C69C?style=flat-square&logo=microsoftpowerpoint&logoColor=white&labelColor=1A1C1F" alt="Deck">
</p>

# Reactive — programación reactiva no bloqueante (WebFlux + Reactor)

> Módulo del *Software Architecture Lab*, categoría **08 · Paradigmas de Programación**. Demuestra
> **un único paradigma**: streams **asíncronos y no bloqueantes** con Spring WebFlux y Project
> Reactor (`Mono`/`Flux`), operadores componibles y **backpressure**. Se contrasta con el modelo
> imperativo bloqueante.

**Categoría:** paradigmas
**Stack:** Spring Boot 3.3.5 · Java 21 · Spring WebFlux · Project Reactor · Docker Compose
**Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)

---

## Conceptos clave

| Término | Significado |
|---|---|
| **Mono / Flux** | Publishers de Reactor: 0-1 elemento (`Mono`) y 0-N elementos (`Flux`). |
| **No bloqueante** | Los hilos no esperan I/O dormidos; un event loop procesa muchos flujos. |
| **Operadores** | `map`, `flatMap`, `filter`, `zip`… componen el pipeline de transformación. |
| **Backpressure** | El suscriptor pide (`request(n)`) a su ritmo; el productor no lo desborda. |

---

## 1. ¿Qué problema resuelve?

El modelo imperativo bloqueante asigna **un hilo por request** que queda **dormido** mientras espera
red o base de datos. Con miles de conexiones concurrentes eso agota hilos y memoria. El paradigma
reactivo describe **qué** hacer con los datos cuando lleguen y deja que un pequeño **event loop**
procese miles de flujos **sin bloquear**, con **backpressure** para que el consumidor no se sature.

## 2. ¿Cuándo utilizarlo?

- Servicios con **mucha I/O concurrente** (gateways, agregadores, proxies, streaming).
- **Server-Sent Events / WebSocket** y feeds en tiempo real.
- Pipelines de datos donde importa **componer** transformaciones asíncronas.
- Cuando el cuello de botella es la **espera de I/O**, no la CPU.

## 3. ¿Cuándo NO utilizarlo?

- Lógica **CPU-bound** o cargas moderadas donde MVC bloqueante alcanza y es más simple.
- Equipos sin experiencia reactiva: la **curva** y el debugging pesan.
- Cuando dependés de librerías **bloqueantes** difíciles de aislar del event loop.

## 4. ¿Qué alternativas existen?

- **Imperativo bloqueante** (Spring MVC): el modelo tradicional, más legible.
- **Virtual threads (Java 21)**: alta concurrencia con estilo bloqueante (ver módulo `concurrent`).
- **CompletableFuture / callbacks**: async sin operadores ni backpressure.
- **Coroutines (Kotlin)**: async de aspecto secuencial.

## 5. ¿Cómo funciona internamente?

```
Flux.range(1..N) ──map(n²)──► filter(impar) ──delayElements──► emite en el tiempo
        ▲                                                            │
        └────────────── request(n)  (backpressure)  ◄───────────────┘  Suscriptor (WebFlux)
```

Los publishers son **lazy**: nada corre hasta el `subscribe` (lo hace WebFlux al servir la
respuesta). En [`NumberService`](./backend/src/main/java/com/ar/laboratory/reactive/NumberService.java)
el `Flux` compone `map/filter/delayElements` y el `Mono` combina dos fuentes async con `zip`.
Diagrama en [`documentacion/Diagrama.mmd`](./documentacion/Diagrama.mmd).

## 6. Implementación paso a paso

1. Usar **`spring-boot-starter-webflux`** (no `-web`): corre sobre Netty, no servlet.
2. Modelar la salida como **`Flux`** (stream) o **`Mono`** (0-1) en el servicio.
3. Componer con **operadores** (`map`, `filter`, `flatMap`, `zip`) — sin bloquear.
4. Devolver el publisher desde el **controller**; WebFlux se suscribe por vos.
5. Para streaming real, producir **`text/event-stream`** (SSE).
6. Testear con **`StepVerifier`** y tiempo virtual, sin `Thread.sleep`.

## 7. Ejecución local con Docker Compose

```bash
cd patterns-lab/08-paradigmas/reactive
docker compose up --build      # API en :8080

# Flux como JSON (llega al completar el stream)
curl "localhost:8080/numbers?count=10"

# Flux como SSE: se ven llegar los eventos en el tiempo (-N = sin buffer)
curl -N "localhost:8080/numbers-stream?count=10"

# Mono compuesto: zip de dos fuentes asíncronas -> (a*10)+(b+5)
curl "localhost:8080/compute?a=3&b=4"
```

## 8. Ventajas y desventajas

**Ventajas**
- Escala ante **alta concurrencia de I/O** con pocos hilos.
- **Backpressure** integrado: el consumidor marca el ritmo.
- Operadores **componibles** y declarativos.
- **Streaming** natural (SSE/WebSocket).

**Desventajas**
- **Curva de aprendizaje** alta; stack traces poco claros.
- Todo el camino debe ser **no bloqueante** (una llamada bloqueante contamina el loop).
- Debugging y tooling más difíciles que en el modelo imperativo.

## 9. Trade-offs

Se **gana** escalabilidad de I/O y streaming; se **resigna** simplicidad y familiaridad. Regla
práctica: reactivo cuando el problema es de **espera de I/O concurrente**; imperativo (o virtual
threads) cuando la carga es moderada o CPU-bound y la legibilidad importa más.

## 10. Referencias

- Project Reactor — *Reference*: https://projectreactor.io/docs/core/release/reference/
- Spring WebFlux: https://docs.spring.io/spring-framework/reference/web/webflux.html
- Reactive Streams (spec): https://www.reactive-streams.org/
- *StepVerifier* (reactor-test): https://projectreactor.io/docs/test/release/reference/

---

## Estructura de esta carpeta

```text
reactive/
├── README.md · docker-compose.yml
├── backend/
│   └── src/main/java/com/ar/laboratory/reactive/
│       ├── ReactiveApplication.java
│       ├── NumberService.java        # pipelines Flux/Mono (map, filter, zip)
│       └── ReactiveController.java   # /numbers, /numbers-stream (SSE), /compute
├── documentacion/  # REACTIVE.pptx · ADR.md · Diagrama.mmd
└── extras/postman_collection.json
```


---

<!-- diagrama-mermaid -->
## 📊 Diagrama

```mermaid
%% Reactivo: pipeline no bloqueante Flux/Mono sobre un event loop, con backpressure
%% Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256
%% LinkedIn: https://www.linkedin.com/in/soriamaximilianorodrigo/
flowchart LR
    SRC[Publisher - Flux.range] -->|map| MAP[n al cuadrado]
    MAP -->|filter| FIL[descarta pares]
    FIL -->|delayElements| EMIT[emite en el tiempo]
    EMIT --> SUB[Suscriptor - WebFlux]
    SUB -.->|request N - backpressure| SRC
    subgraph EventLoop [Netty event loop - pocos hilos]
      MAP
      FIL
      EMIT
    end
    classDef c fill:#0F2A3F,stroke:#14B8A6,color:#fff;
    class SRC,SUB c;
```


---

<!-- deck-preview -->
## 🎞️ Presentación

<p align="center">
  <a href="documentacion/REACTIVE.pdf">
    <img width="70%" src="documentacion/imagenes/deck-preview.png" alt="Deck (primera slide)">
  </a>
</p>

> Deck completo (8 páginas) en [`REACTIVE.pdf`](documentacion/REACTIVE.pdf).
