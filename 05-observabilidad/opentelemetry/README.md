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

# OpenTelemetry — spans, traces y context

> Módulo del *Software Architecture Lab*. Demuestra **un único concepto**: el modelo de
> **OpenTelemetry** (OTel) para instrumentar código: una operación se descompone en **spans**,
> todos comparten un **traceId**, cada uno tiene su **spanId** y un **parentSpanId** que arma el
> árbol de la **traza**, y el **context** se propaga entre operaciones.

**Categoría:** observabilidad
**Stack:** Spring Boot 3 · Java 21 · Tracer en memoria (sin collector) · Docker Compose
**Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)

> **Demo conceptual:** para ser auto-contenida y sin dependencias de red, el tracer está escrito
> a mano y guarda los spans **en memoria** (no exporta a OTLP/Jaeger). El foco es el modelo de
> datos y la propagación de contexto; en producción se usa el SDK de OpenTelemetry + un exporter.

---

## Conceptos clave

| Término | Significado |
|---|---|
| **Span** | Una unidad de trabajo con nombre, inicio, fin y duración. |
| **Trace** | El árbol de spans de una operación; los une un `traceId`. |
| **Context** | El "span activo" que se propaga para enlazar padre e hijo. |
| **traceId / spanId / parentSpanId** | Identificadores que arman el árbol. |

---

## 1. ¿Qué problema resuelve?

En un sistema distribuido, una sola request se descompone en muchas operaciones (controller,
servicio, consulta a base, llamada a otro servicio). Sin una forma estándar de **correlacionar**
esas operaciones, es imposible saber **dónde** se fue el tiempo o **qué** falló. OpenTelemetry
define un modelo común de **spans/traces/context** y un protocolo (**OTLP**) para instrumentar
una vez y exportar a cualquier backend (Jaeger, Tempo, Datadog...). Este módulo muestra el
corazón del modelo: cómo se crean spans, cómo comparten `traceId` y cómo se arma el árbol.

## 2. ¿Cuándo utilizarlo?

- Cuando necesitás **entender la latencia** de una operación descomponiéndola en pasos.
- Para **estandarizar** la instrumentación con un formato vendor-neutral (OTLP).
- Cuando querés correlacionar trazas con **logs y métricas** (los tres pilares).
- En arquitecturas de **microservicios** donde el flujo cruza procesos.

## 3. ¿Cuándo NO utilizarlo?

- En un script o job trivial donde no hay nada que descomponer.
- Si no tenés backend/collector para **almacenar y consultar** las trazas (sin destino, sólo
  agregás overhead).
- Cuando el costo de instrumentar todo supera el valor: empezá por los **caminos críticos**.

## 4. ¿Qué alternativas existen?

- **Instrumentación específica de un vendor** (Datadog APM, New Relic) — potente pero acoplada.
- **Correlation ID + logs estructurados** (ver módulos `correlation-id` y `structured-logging`) —
  más simple, sin el árbol de tiempos.
- **Métricas** (ver módulo `metrics`) — agregados, no el detalle por request.
- **Zipkin / Jaeger nativos** — precursores; hoy convergen en OpenTelemetry.

## 5. ¿Cómo funciona?

```
Operación "work"
  └─ span "handle-work"   traceId=T  spanId=A  parent=∅   (raíz)
       └─ span "db-query" traceId=T  spanId=B  parent=A   (hijo)
```

El [`InMemoryTracer`](./backend/src/main/java/com/ar/laboratory/opentelemetry/InMemoryTracer.java)
mantiene una **pila de contexto** por hilo. Al iniciar un span, el span activo en el tope de la
pila se vuelve su **padre** y le presta el `traceId`; si la pila está vacía, se abre una traza
nueva (span raíz). Al cerrar un span se calcula su duración y se lo guarda. Diagrama en
[`documentacion/Diagrama.mmd`](./documentacion/Diagrama.mmd).

## 6. Implementación paso a paso

1. Modelar el **`Span`** con `traceId`, `spanId`, `parentSpanId`, inicio, fin y duración.
2. Crear un **tracer** con una **pila de contexto** por hilo (el *current context*).
3. `startSpan(name)`: tomar el span del tope como padre, heredar su `traceId`, apilar el nuevo.
4. `endSpan(span)`: fijar el fin, desapilar y registrar.
5. Instrumentar la operación de negocio abriendo un span padre y uno hijo.
6. Exponer la traza armada por REST (en producción: exportar por **OTLP**).

## 7. Ejecución local con Docker Compose

```bash
cd patterns-lab/05-observabilidad/opentelemetry
docker compose up --build      # API en :8080

# Ejecuta la operación instrumentada: crea span padre + hijo y devuelve la traza
curl localhost:8080/work

# Lista todos los spans registrados por el tracer
curl localhost:8080/traces
```

Respuesta de `/work` (resumida): un `traceId` común y dos spans, donde el hijo `db-query`
referencia al padre `handle-work` por `parentSpanId`.

## 8. Ventajas y desventajas

**Ventajas**
- Modelo **estándar y vendor-neutral** (OTLP): instrumentás una vez.
- Descompone la latencia por paso; se ve **dónde** se va el tiempo.
- Se correlaciona con logs y métricas (los tres pilares).

**Desventajas**
- Requiere **instrumentar** el código (aunque hay auto-instrumentación).
- Necesita un **backend** (collector + store) para explotar las trazas.
- Overhead y **muestreo** a considerar en alto volumen.

## 9. Trade-offs

Se **gana** visibilidad extremo a extremo y un estándar común. Se **resigna** simplicidad
(hay que instrumentar y operar un pipeline de trazas) y algo de **overhead**, que se mitiga con
**sampling**. Regla práctica: instrumentar primero los **caminos críticos** y muestrear el resto.

## 10. Referencias

- OpenTelemetry — *Concepts / Traces*: https://opentelemetry.io/docs/concepts/signals/traces/
- Spans & Context: https://opentelemetry.io/docs/concepts/context-propagation/
- OTLP (protocolo): https://opentelemetry.io/docs/specs/otlp/
- OpenTelemetry Java: https://opentelemetry.io/docs/languages/java/

---

## Estructura de esta carpeta

```text
opentelemetry/
├── README.md · docker-compose.yml
├── backend/src/main/java/com/ar/laboratory/opentelemetry/
│   ├── OpenTelemetryApplication.java
│   ├── Span.java              # traceId · spanId · parentSpanId · duración
│   ├── InMemoryTracer.java    # pila de contexto por hilo (arma el árbol)
│   └── WorkController.java     # GET /work y GET /traces
├── documentacion/  # OPENTELEMETRY.pptx · ADR.md · Diagrama.mmd
└── extras/postman_collection.json
```


---

<!-- diagrama-mermaid -->
## 📊 Diagrama

```mermaid
%% OpenTelemetry: una operación descompuesta en spans que forman el árbol de una traza
%% Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256
%% LinkedIn: https://www.linkedin.com/in/soriamaximilianorodrigo/
flowchart TD
    REQ[GET /work] --> ROOT[span handle-work - traceId=T spanId=A parent=none]
    ROOT --> CHILD[span db-query - traceId=T spanId=B parent=A]
    ROOT --> STORE[(InMemoryTracer - spans registrados)]
    CHILD --> STORE
    STORE --> OUT[Traza armada: traceId + arbol de spans]
    classDef c fill:#0F2A3F,stroke:#14B8A6,color:#fff;
    class ROOT,CHILD,STORE c;
```


---

<!-- deck-preview -->
## 🎞️ Presentación

<p align="center">
  <a href="documentacion/OPENTELEMETRY.pdf">
    <img width="70%" src="documentacion/imagenes/deck-preview.png" alt="Deck (primera slide)">
  </a>
</p>

> Deck completo (8 páginas) en [`OPENTELEMETRY.pdf`](documentacion/OPENTELEMETRY.pdf).
