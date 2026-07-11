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

# Concurrent — programación concurrente y paralela (CompletableFuture + virtual threads)

> Módulo del *Software Architecture Lab*, categoría **08 · Paradigmas de Programación**. Demuestra
> **un único paradigma**: ejecutar N tareas a la vez y combinar resultados con `CompletableFuture`,
> `ExecutorService` y **virtual threads** de Java 21, contrastando el tiempo contra la ejecución
> secuencial.

**Categoría:** paradigmas
**Stack:** Spring Boot 3.3.5 · Java 21 · CompletableFuture · Virtual Threads · Docker Compose
**Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)

---

## Conceptos clave

| Término | Significado |
|---|---|
| **Concurrencia** | Estructurar el programa en tareas que progresan de forma independiente. |
| **Paralelismo** | Ejecutar tareas realmente al mismo tiempo (varios núcleos). |
| **Virtual threads** | Hilos livianos de Java 21: miles a costo mínimo, ideales para I/O. |
| **Race condition** | Bug por acceso concurrente sin sincronizar a estado compartido mutable. |

---

## 1. ¿Qué problema resuelve?

Cuando una request debe hacer **N trabajos independientes** con espera de I/O (llamar a varios
servicios, leer varias fuentes), hacerlos **en secuencia** suma latencias: el total es la **suma** de
todos. Ejecutándolos **concurrentemente**, el total se acerca al de la **tarea más lenta**. Los
virtual threads de Java 21 permiten lanzar **miles** de tareas de I/O sin agotar el sistema.

## 2. ¿Cuándo utilizarlo?

- Varias operaciones **independientes** con espera de I/O (fan-out a servicios/DB).
- Necesitás **reducir latencia** combinando resultados en paralelo.
- Cargas con **mucha concurrencia de I/O** (virtual threads).
- Trabajo **CPU-bound** divisible entre núcleos (pool acotado a núcleos).

## 3. ¿Cuándo NO utilizarlo?

- Tareas **dependientes** en cadena (el paralelismo no ayuda).
- Lógica trivial donde la **complejidad** (races, deadlocks) no se justifica.
- Cuando ya usás un modelo **reactivo** de punta a punta.

## 4. ¿Qué alternativas existen?

- **Secuencial** (simple; latencia = suma de tareas).
- **Pool fijo de platform threads** (paralelismo acotado; caro por hilo).
- **Programación reactiva** (WebFlux/Reactor; no bloqueante — ver módulo `reactive`).
- **Parallel streams** / **Fork-Join** para CPU-bound.

## 5. ¿Cómo funciona internamente?

```
GET /parallel?tasks=N
  ├─ secuencial:        tarea1 → tarea2 → … → tareaN     (tiempo ≈ N × 200ms)
  └─ virtual threads:   tarea1 ┐
                        tarea2 ├─ CompletableFuture.allOf(...).join()   (tiempo ≈ 200ms)
                        tareaN ┘
```

[`TaskService`](./backend/src/main/java/com/ar/laboratory/concurrent/TaskService.java) mide tres
estrategias (secuencial, virtual threads, pool fijo) y una demo de **race condition** (contador
inseguro vs `AtomicInteger`). Diagrama en
[`documentacion/Diagrama.mmd`](./documentacion/Diagrama.mmd).

## 6. Implementación paso a paso

1. Modelar cada trabajo como una **tarea** (`Supplier`/`Runnable`).
2. Crear un **executor**: `Executors.newVirtualThreadPerTaskExecutor()` (I/O) o pool fijo (CPU).
3. Lanzar con **`CompletableFuture.supplyAsync(task, exec)`**.
4. Combinar con **`allOf(...).join()`** (o `thenCombine`, `thenCompose`).
5. Proteger el estado compartido con **atómicos**/locks o usar **inmutabilidad**.
6. Cerrar el executor (**try-with-resources** con virtual threads).

## 7. Ejecución local con Docker Compose

```bash
cd patterns-lab/08-paradigmas/concurrent
docker compose up --build      # API en :8080

# Tiempos: secuencial vs virtual threads vs pool fijo (8 tareas de ~200ms)
curl "localhost:8080/parallel?tasks=8"
# -> { "sequentialMs": ~1600, "virtualThreadsMs": ~210, "speedupVirtual": "7.x" }

# Race condition: el contador inseguro pierde updates; el atómico no
curl "localhost:8080/race?threads=8&iters=100000"
# -> { "expected": 800000, "unsafeCounter": < 800000, "safeCounter": 800000 }
```

## 8. Ventajas y desventajas

**Ventajas**
- Latencia total ≈ la de la **tarea más lenta**, no la suma.
- **Virtual threads** escalan la I/O sin tunear pools.
- Composición de resultados con **CompletableFuture**.
- Aprovecha **múltiples núcleos** para CPU-bound.

**Desventajas**
- **Complejidad**: race conditions, deadlocks, visibilidad de memoria.
- Testing **no determinista**; bugs difíciles de reproducir.
- Paralelismo real **acotado** por núcleos y recursos externos.

## 9. Trade-offs

Se **gana** latencia y throughput; se **resigna** simplicidad y determinismo. Regla práctica:
virtual threads + CompletableFuture para **fan-out de I/O**; pool acotado a núcleos para
**CPU-bound**; secuencial cuando las tareas son **dependientes** o pocas. Nunca compartir estado
mutable sin protección.

## 10. Referencias

- JEP 444 — *Virtual Threads*: https://openjdk.org/jeps/444
- `CompletableFuture` (Javadoc): https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/concurrent/CompletableFuture.html
- *Java Concurrency in Practice* — Goetz et al.
- Oracle — *Concurrency tutorial*: https://docs.oracle.com/javase/tutorial/essential/concurrency/

---

## Estructura de esta carpeta

```text
concurrent/
├── README.md · docker-compose.yml
├── backend/
│   └── src/main/java/com/ar/laboratory/concurrent/
│       ├── ConcurrentApplication.java
│       ├── TaskService.java          # secuencial / virtual threads / pool + race demo
│       └── ConcurrentController.java # /parallel, /race
├── documentacion/  # CONCURRENT.pptx · ADR.md · Diagrama.mmd
└── extras/postman_collection.json
```


---

<!-- diagrama-mermaid -->
## 📊 Diagrama

```mermaid
%% Concurrencia: N tareas en paralelo con CompletableFuture y virtual threads vs secuencial
%% Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256
%% LinkedIn: https://www.linkedin.com/in/soriamaximilianorodrigo/
flowchart LR
    REQ[GET /parallel tasks=N] --> SPLIT[lanza N tareas]
    SPLIT --> VT[Executors.newVirtualThreadPerTaskExecutor]
    VT --> T1[tarea 1 - I/O]
    VT --> T2[tarea 2 - I/O]
    VT --> T3[tarea N - I/O]
    T1 --> JOIN[allOf .join - combina]
    T2 --> JOIN
    T3 --> JOIN
    JOIN --> RES[tiempos: secuencial vs paralelo]
    classDef c fill:#0F2A3F,stroke:#14B8A6,color:#fff;
    class REQ,VT,JOIN c;
```


---

<!-- deck-preview -->
## 🎞️ Presentación

<p align="center">
  <a href="documentacion/CONCURRENT.pdf">
    <img width="70%" src="documentacion/imagenes/deck-preview.png" alt="Deck (primera slide)">
  </a>
</p>

> Deck completo (8 páginas) en [`CONCURRENT.pdf`](documentacion/CONCURRENT.pdf).
