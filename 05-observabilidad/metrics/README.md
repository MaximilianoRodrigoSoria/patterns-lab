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
  <img src="https://img.shields.io/badge/Patterns_Lab-05%C2%B7Observabilidad-02ECB6?style=flat-square&labelColor=1A1C1F" alt="Categoría">
  <img src="https://img.shields.io/badge/Postman-Collection-06C69C?style=flat-square&logo=postman&logoColor=white&labelColor=1A1C1F" alt="Postman">
  <img src="https://img.shields.io/badge/Deck-8_páginas-06C69C?style=flat-square&logo=microsoftpowerpoint&logoColor=white&labelColor=1A1C1F" alt="Deck">
</p>

# Metrics — Micrometer + Actuator Prometheus

> Módulo del *Software Architecture Lab*. Demuestra **un único concepto**: instrumentar un
> endpoint de negocio con los tres instrumentos de **Micrometer** (**counter**, **timer**,
> **gauge**) y exponerlos en formato **Prometheus** vía **Actuator** (`/actuator/prometheus`)
> para que un scraper los recolecte y Grafana los grafique.

**Categoría:** observabilidad
**Stack:** Spring Boot 3 · Java 21 · Micrometer + Actuator (registry Prometheus) · Docker Compose
**Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)

---

## Conceptos clave

| Término | Significado |
|---|---|
| **Counter** | Contador que sólo sube (nº de checkouts, errores, requests). |
| **Timer** | Mide duración y frecuencia (latencia p50/p95/p99). |
| **Gauge** | Valor instantáneo que sube y baja (in-flight, tamaño de cola). |
| **Micrometer** | Fachada de métricas (SLF4J de las métricas): un API, muchos backends. |
| **/actuator/prometheus** | Endpoint que expone las métricas en formato Prometheus. |

---

## 1. ¿Qué problema resuelve?

Para operar un servicio no alcanza con logs y trazas: hace falta ver **tendencias agregadas** —
¿cuántos checkouts por segundo?, ¿cuál es la latencia p99?, ¿cuántas operaciones hay en curso?.
Las **métricas** responden eso con números baratos de calcular y almacenar. **Micrometer** ofrece
un API único (counter/timer/gauge) que se exporta a muchos backends; **Actuator** las publica en
`/actuator/prometheus` para que Prometheus las **scrapee** y Grafana las grafique y alerte.

## 2. ¿Cuándo utilizarlo?

- Para monitorear los **golden signals**: latencia, tráfico, errores, saturación.
- Cuando querés **dashboards** y **alertas** (SLO/SLA) sobre tendencias.
- Para alimentar **autoescalado** (HPA de Kubernetes con métricas custom).
- En cualquier servicio de producción que necesite ser **observado**.

## 3. ¿Cuándo NO utilizarlo?

- Para investigar **una** request puntual (usá trazas/logs, no métricas agregadas).
- Si no tenés dónde **scrapear/almacenar** (sin Prometheus/backend, sólo agregás endpoints).
- Cuando necesitás el **detalle** por evento: las métricas pierden la dimensión individual.

## 4. ¿Qué alternativas existen?

- **Logs estructurados** (ver módulo `structured-logging`) — detalle por evento, no agregados.
- **Trazas** (ver módulos `opentelemetry` / `distributed-tracing`) — latencia por request.
- **Push gateways / StatsD** — modelo *push* en vez del *pull* de Prometheus.
- **APM propietario** (Datadog, New Relic) — métricas + APM integrados, acoplado al vendor.

## 5. ¿Cómo funciona?

```
GET /checkout
  inFlight++  (gauge)                        ┌─ orders.inflight (gauge)
  timer.record { work; counter++ }  ──────►  ├─ orders.placed.total (counter)
  inFlight--                                 └─ orders.processing.time (timer)
                         │
                         ▼
     GET /actuator/prometheus   ← Prometheus scrapea cada N segundos → Grafana
```

El [`CheckoutService`](./backend/src/main/java/com/ar/laboratory/metrics/CheckoutService.java)
registra los tres medidores en el `MeterRegistry` y los actualiza en cada checkout. Diagrama en
[`documentacion/Diagrama.mmd`](./documentacion/Diagrama.mmd).

## 6. Implementación paso a paso

1. Agregar la dependencia `io.micrometer:micrometer-registry-prometheus`.
2. Exponer `prometheus` en `management.endpoints.web.exposure.include`.
3. Inyectar el `MeterRegistry` y **registrar** counter, timer y gauge una sola vez.
4. En el endpoint de negocio, **actualizarlos**: `counter.increment()`, `timer.record(...)`,
   incrementar/decrementar el `AtomicInteger` del gauge.
5. Verificar en `/actuator/prometheus`; configurar Prometheus para scrapear y Grafana para graficar.

## 7. Ejecución local con Docker Compose

```bash
cd patterns-lab/05-observabilidad/metrics
docker compose up --build      # API en :8080

# Genera actividad de negocio (repetí para mover los números)
curl localhost:8080/checkout
curl localhost:8080/checkout

# Métricas en formato Prometheus (filtramos las de negocio)
curl -s localhost:8080/actuator/prometheus | grep -E "orders_(placed_total|processing_time|inflight)"
```

Vas a ver `orders_placed_total`, `orders_processing_time_seconds_*` y `orders_inflight` con sus
valores actuales.

## 8. Ventajas y desventajas

**Ventajas**
- Números **baratos** de calcular/almacenar; ideales para tendencias.
- Base de **dashboards, alertas y SLOs**; alimentan autoescalado.
- Micrometer **desacopla** el código del backend de métricas.

**Desventajas**
- **Agregan**: pierden el detalle por request (no sirven para un caso puntual).
- La **cardinalidad** alta (muchos tags) puede explotar el costo.
- Requieren un **stack** (Prometheus/Grafana) para explotarlas.

## 9. Trade-offs

Se **gana** visión agregada y barata para operar. Se **resigna** el detalle individual (para eso
están logs y trazas) y hay que **cuidar la cardinalidad** de los tags. Métricas, logs y trazas
son **complementarios**: métricas para el *qué está pasando*, trazas/logs para el *por qué*.

## 10. Referencias

- Micrometer — *Concepts*: https://micrometer.io/docs/concepts
- Spring Boot Actuator (Metrics): https://docs.spring.io/spring-boot/reference/actuator/metrics.html
- Prometheus: https://prometheus.io/docs/introduction/overview/
- Grafana: https://grafana.com/docs/

---

## Estructura de esta carpeta

```text
metrics/
├── README.md · docker-compose.yml
├── backend/src/main/java/com/ar/laboratory/metrics/
│   ├── MetricsApplication.java
│   ├── CheckoutService.java     # counter + timer + gauge sobre el MeterRegistry
│   └── CheckoutController.java    # GET /checkout
├── documentacion/  # METRICS.pptx · ADR.md · Diagrama.mmd
└── extras/postman_collection.json
```


---

<!-- diagrama-mermaid -->
## 📊 Diagrama

```mermaid
%% Metrics: un endpoint alimenta counter/timer/gauge, expuestos en /actuator/prometheus
%% Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256
%% LinkedIn: https://www.linkedin.com/in/soriamaximilianorodrigo/
flowchart LR
    REQ[GET /checkout] --> SVC[CheckoutService]
    SVC -->|increment| C[Counter orders.placed.total]
    SVC -->|record| T[Timer orders.processing.time]
    SVC -->|set| G[Gauge orders.inflight]
    C --> REG[(MeterRegistry Prometheus)]
    T --> REG
    G --> REG
    REG --> EP[/actuator/prometheus/]
    EP --> PROM[Prometheus scrape] --> GRAF[Grafana dashboards y alertas]
    classDef c fill:#0F2A3F,stroke:#14B8A6,color:#fff;
    class SVC,REG,EP c;
```


---

<!-- deck-preview -->
## 🎞️ Presentación

<p align="center">
  <a href="documentacion/METRICS.pdf">
    <img width="70%" src="documentacion/imagenes/deck-preview.png" alt="Deck (primera slide)">
  </a>
</p>

> Deck completo (8 páginas) en [`METRICS.pdf`](documentacion/METRICS.pdf).
