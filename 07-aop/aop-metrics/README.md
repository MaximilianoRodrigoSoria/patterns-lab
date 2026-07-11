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

# AOP · Métricas / timing — instrumentación declarativa con `@Timed`

> Módulo del *Software Architecture Lab*. Demuestra **un único concepto**: instrumentar métodos
> con AOP. Una anotación propia `@Timed` marca el método a medir y un `@Aspect` con advice
> `@Around` cronometra su **duración** y cuenta sus **invocaciones**. Las métricas agregadas
> (conteo, total, promedio y máximo por método) se exponen en `GET /metrics-aop`, sin que el
> negocio toque un cronómetro.

**Categoría:** 07 · AOP (Programación Orientada a Aspectos)
**Stack:** Spring Boot 3.3.5 · Java 21 · `spring-boot-starter-aop` (AspectJ) · Docker Compose
**Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)

---

## Conceptos clave

| Término | Significado |
|---|---|
| **Instrumentación** | Medir el comportamiento del código (tiempo, conteo) en runtime. |
| **Advice `@Around`** | Envuelve el método: marca `start`, ejecuta, mide en `finally`. |
| **Registro de métricas** | Acumulador thread-safe por método (count, total, avg, max). |
| **Observabilidad** | Exponer esas métricas para monitoreo y diagnóstico. |

---

## 1. ¿Qué problema resuelve?

Saber cuánto tarda y cuántas veces se llama cada método es clave para diagnosticar rendimiento,
pero instrumentar a mano (`long t = System.nanoTime(); ...; log/registrar`) en cada método es
repetitivo, propenso a olvidos y contamina la lógica. AOP permite escribir el cronometraje **una
sola vez** en un aspecto y activarlo con `@Timed`, midiendo de forma **uniforme** todos los
métodos marcados y publicando las métricas agregadas en un endpoint.

## 2. ¿Cuándo utilizarlo?

- Para medir latencia y conteo de métodos críticos sin ensuciar el negocio.
- Para exponer métricas propias de forma consistente y centralizada.
- En diagnósticos rápidos donde no querés cablear Micrometer en cada método.
- Como base didáctica para entender cómo Micrometer/`@Timed` funcionan por dentro.

## 3. ¿Cuándo NO utilizarlo?

- Cuando ya usás **Micrometer + Actuator/Prometheus** (usá su `@Timed`, más completo).
- Para *tracing* distribuido entre servicios (usá OpenTelemetry).
- En rutas ultra hot-path donde el overhead del proxy/medición importe.
- Métricas que requieren *tags* dimensionales ricos y backends de series temporales.

## 4. ¿Qué alternativas existen?

- **Micrometer** con su `@Timed` + Actuator + Prometheus/Grafana (producción).
- **OpenTelemetry** para trazas y métricas estandarizadas.
- **Spring Boot Actuator** `http.server.requests` (métricas de endpoints, no de métodos).
- **Instrumentación manual** (lo que este patrón encapsula).

## 5. ¿Cómo funciona internamente?

```
fibonacci(30) ──► Proxy Spring AOP
        │
        ├─ @Around TimedAspect.measure()
        │     start = nanoTime()
        │     try   { proceed() }          ← ejecuta el método real
        │     finally { millis = (nanoTime()-start)/1e6; registry.record("fibonacci", millis) }
        │
        └─ GET /metrics-aop → { "fibonacci": {count, totalMillis, avgMillis, maxMillis}, ... }
```

El [`TimedAspect`](./backend/src/main/java/com/ar/laboratory/aopmetrics/shared/TimedAspect.java)
cronometra en un bloque `finally` (mide incluso si el método falla) y delega en el
[`MetricsRegistry`](./backend/src/main/java/com/ar/laboratory/aopmetrics/shared/MetricsRegistry.java),
un bean compartido con un `ConcurrentHashMap` de acumuladores. Diagrama en
[`documentacion/Diagrama.mmd`](./documentacion/Diagrama.mmd).

## 6. Implementación paso a paso

1. Agregar `spring-boot-starter-aop`.
2. Crear la anotación `@Timed(value)` con `@Retention(RUNTIME)`.
3. Crear un `MetricsRegistry` (bean) con acumuladores thread-safe por métrica.
4. Escribir el `@Aspect` con `@Around("@annotation(timed)")` que mide en `finally`.
5. Registrar la duración en el `MetricsRegistry`.
6. Exponer `GET /metrics-aop` que devuelve el snapshot del registro.

## 7. Ejecución local con Docker Compose

```bash
cd patterns-lab/07-aop/aop-metrics
docker compose up --build      # API en :8080

curl localhost:8080/api/v1/fibonacci/30      # calcula (método @Timed)
curl localhost:8080/api/v1/fibonacci/35      # otra invocación
curl localhost:8080/api/v1/prime/1000003     # chequea primo (otro método @Timed)
curl localhost:8080/metrics-aop              # {"fibonacci":{"count":2,"avgMillis":...},"isPrime":{...}}
```

## 8. Ventajas y desventajas

**Ventajas**
- Instrumentación **uniforme** y centralizada.
- Negocio libre de cronómetros y contadores.
- Activación **declarativa** con `@Timed`.
- Mide incluso cuando el método lanza excepción.

**Desventajas**
- Métricas **en memoria** (se pierden al reiniciar; sin persistencia ni series temporales).
- Sin *tags* dimensionales ni percentiles como Micrometer.
- Overhead del proxy AOP en cada llamada medida.
- No cubre *tracing* entre servicios.

## 9. Trade-offs

Se **gana** simplicidad y control del mecanismo; se **resigna** la riqueza de un stack de
observabilidad real (percentiles, tags, exportadores, dashboards). Regla práctica: para *entender
o instrumentar puntualmente*, este aspecto alcanza; para **producción**, Micrometer + Prometheus.

## 10. Referencias

- Spring AOP: https://docs.spring.io/spring-framework/reference/core/aop.html
- Micrometer — `@Timed`: https://docs.micrometer.io/micrometer/reference/concepts/timers.html
- Spring Boot Actuator — Metrics: https://docs.spring.io/spring-boot/reference/actuator/metrics.html

---

## Estructura de esta carpeta

```text
aop-metrics/
├── README.md · docker-compose.yml
├── backend/
│   └── src/main/java/com/ar/laboratory/aopmetrics/
│       ├── AopMetricsApplication.java
│       ├── shared/   # Timed · TimedAspect · MetricsRegistry · MethodStat · MetricsProperties
│       └── example/  # MathController · MathService
├── documentacion/  # AOP-METRICS.pptx · ADR.md · Diagrama.mmd
└── extras/postman_collection.json
```


---

<!-- diagrama-mermaid -->
## 📊 Diagrama

```mermaid
%% Flujo del aspecto de metricas (@Timed, advice @Around)
%% Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256
%% LinkedIn: https://www.linkedin.com/in/soriamaximilianorodrigo/
flowchart TD
    A["Cliente<br/>GET /fibonacci/30"] --> B["Proxy Spring AOP"]
    B --> C{"Join point:<br/>metodo con @Timed"}
    C --> D["@Around TimedAspect.measure()<br/>start = nanoTime()"]
    D --> E["proceed(): ejecuta el metodo real"]
    E --> F["finally: millis = (nanoTime - start)/1e6"]
    F --> G["MetricsRegistry.record('fibonacci', millis)<br/>count++, total+=, max=maxObservado"]
    G --> H["return resultado"]
    I["Cliente<br/>GET /metrics-aop"] --> J["MetricsRegistry.snapshot()<br/>count / total / avg / max por metodo"]

    classDef c fill:#0F2A3F,stroke:#14B8A6,color:#fff;
    class A,B,C,D,E,F,G,H,I,J c;
```


---

<!-- deck-preview -->
## 🎞️ Presentación

<p align="center">
  <a href="documentacion/AOP-METRICS.pdf">
    <img width="70%" src="documentacion/imagenes/deck-preview.png" alt="Deck (primera slide)">
  </a>
</p>

> Deck completo (8 páginas) en [`AOP-METRICS.pdf`](documentacion/AOP-METRICS.pdf).
