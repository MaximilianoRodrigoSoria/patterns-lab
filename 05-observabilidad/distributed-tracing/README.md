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

# Distributed Tracing — una traza a través de varios servicios

> Módulo del *Software Architecture Lab*. Demuestra **un único concepto**: cómo una **traza**
> atraviesa **varios servicios**. `ServiceA` llama a `ServiceB` **propagando el `traceId`** por un
> header; B continúa la traza (mismo `traceId`, A como padre) en vez de empezar una nueva. El
> resultado es una traza distribuida con ambos spans cosidos.

**Categoría:** observabilidad
**Stack:** Spring Boot 3 · Java 21 · dos servicios en un proceso · Docker Compose
**Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)

> **Demo conceptual:** para ser auto-contenida, los dos "servicios" viven en el mismo proceso y
> el contexto se pasa como objeto (`TraceContext`) en lugar de un header HTTP real. En producción
> el `traceId` viaja en headers (`traceparent` de **W3C Trace Context**) entre procesos.

---

## Conceptos clave

| Término | Significado |
|---|---|
| **Propagación** | Pasar el contexto de traza (`traceId`, `parentSpanId`) al siguiente servicio. |
| **W3C Trace Context** | Estándar del header `traceparent` para propagar la traza por HTTP. |
| **Span de servicio** | Cada servicio emite su span, con su nombre y duración. |
| **Traza distribuida** | El árbol de spans de todos los servicios, unido por un `traceId`. |

---

## 1. ¿Qué problema resuelve?

Cuando una request cruza **varios servicios**, cada uno la ve de forma aislada. Sin propagar un
identificador común, no hay forma de saber que "el span de A" y "el span de B" pertenecen a la
**misma** operación. El trazado distribuido resuelve esto **propagando el `traceId`** entre
servicios: cada uno continúa la traza en lugar de empezar una nueva, y al final se puede
reconstruir el **camino completo** y ver en qué servicio se fue el tiempo o dónde falló.

## 2. ¿Cuándo utilizarlo?

- En **microservicios** donde una request pasa por 2 o más servicios.
- Para diagnosticar **latencia** y **fallos** que cruzan fronteras de proceso.
- Cuando ya usás un modelo de spans (OpenTelemetry) y querés **coserlo** entre servicios.
- En arquitecturas con **colas/eventos** donde el contexto también debe viajar.

## 3. ¿Cuándo NO utilizarlo?

- En un **monolito** simple sin llamadas entre procesos (una traza local alcanza).
- Si no tenés un **backend de trazas** para ensamblar y consultar los spans.
- Cuando el volumen es tan alto que hay que **muestrear** agresivamente y aún así el costo no
  compensa para caminos no críticos.

## 4. ¿Qué alternativas existen?

- **Correlation ID** (ver módulo `correlation-id`) — propaga un id por logs, sin árbol de tiempos.
- **Logs estructurados centralizados** — correlación por campo, sin la topología de la traza.
- **APM propietario** (Datadog, New Relic) — propagación automática, acoplada al vendor.
- **OpenTelemetry** (ver módulo `opentelemetry`) — el modelo de spans que este módulo cose entre
  servicios.

## 5. ¿Cómo funciona?

```
GET /trace
  ServiceA  span "handle-request"  traceId=T  spanId=A  parent=∅
     │  propaga { traceId=T, parentSpanId=A }  (header traceparent)
     ▼
  ServiceB  span "load-inventory"  traceId=T  spanId=B  parent=A
```

[`ServiceA`](./backend/src/main/java/com/ar/laboratory/distributedtracing/ServiceA.java) abre la
traza y llama a [`ServiceB`](./backend/src/main/java/com/ar/laboratory/distributedtracing/ServiceB.java)
pasándole un [`TraceContext`](./backend/src/main/java/com/ar/laboratory/distributedtracing/TraceContext.java).
B crea su span con el **mismo `traceId`** y a A como padre. Diagrama en
[`documentacion/Diagrama.mmd`](./documentacion/Diagrama.mmd).

## 6. Implementación paso a paso

1. En el servicio de entrada, generar el `traceId` y el span raíz.
2. Antes de llamar al siguiente servicio, **serializar** el contexto (`traceId`, `parentSpanId`)
   en un header (`traceparent`).
3. En el servicio receptor, **leer** el header y reconstruir el `TraceContext`.
4. Crear el span del receptor con el **mismo `traceId`** y como padre el `parentSpanId` recibido.
5. Ensamblar todos los spans por `traceId` para reconstruir la traza distribuida.

## 7. Ejecución local con Docker Compose

```bash
cd patterns-lab/05-observabilidad/distributed-tracing
docker compose up --build      # API en :8080

# ServiceA llama a ServiceB propagando el traceId; devuelve la traza con 2 spans
curl localhost:8080/trace
```

En la respuesta, `service-a` y `service-b` comparten el mismo `traceId`, y el span de B tiene
`parentSpanId` igual al `spanId` de A.

## 8. Ventajas y desventajas

**Ventajas**
- Reconstruye el **camino completo** de una request a través de servicios.
- Localiza el servicio **culpable** de latencia o error.
- Estándar de propagación (**W3C Trace Context**) interoperable entre stacks.

**Desventajas**
- Requiere **propagar** el contexto en cada salto (HTTP, colas, gRPC).
- Necesita un **backend** para ensamblar y visualizar.
- **Overhead** y muestreo a gestionar en alto volumen.

## 9. Trade-offs

Se **gana** visibilidad extremo a extremo entre procesos. Se **resigna** simplicidad: cada
integración debe **propagar** el contexto, y hay que operar un pipeline de trazas. Si un servicio
"rompe la cadena" (no propaga), la traza queda cortada. Regla práctica: usar librerías de
auto-propagación (OpenTelemetry) y **muestrear** lo no crítico.

## 10. Referencias

- OpenTelemetry — *Context Propagation*: https://opentelemetry.io/docs/concepts/context-propagation/
- W3C Trace Context: https://www.w3.org/TR/trace-context/
- Distributed Tracing (concepto): https://opentelemetry.io/docs/concepts/observability-primer/#distributed-traces
- Jaeger: https://www.jaegertracing.io/docs/latest/

---

## Estructura de esta carpeta

```text
distributed-tracing/
├── README.md · docker-compose.yml
├── backend/src/main/java/com/ar/laboratory/distributedtracing/
│   ├── DistributedTracingApplication.java
│   ├── TraceContext.java     # lo que se propaga (traceId + parentSpanId)
│   ├── Span.java             # span con nombre de servicio
│   ├── ServiceA.java         # abre la traza y propaga el contexto
│   ├── ServiceB.java         # continúa la traza (mismo traceId)
│   └── TraceController.java   # GET /trace
├── documentacion/  # DISTRIBUTED-TRACING.pptx · ADR.md · Diagrama.mmd
└── extras/postman_collection.json
```


---

<!-- diagrama-mermaid -->
## 📊 Diagrama

```mermaid
%% Distributed Tracing: ServiceA propaga el traceId a ServiceB; ambos spans forman una traza
%% Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256
%% LinkedIn: https://www.linkedin.com/in/soriamaximilianorodrigo/
flowchart LR
    REQ[GET /trace] --> A[ServiceA - span handle-request traceId=T spanId=A]
    A -->|propaga header traceparent: traceId=T parent=A| B[ServiceB - span load-inventory traceId=T spanId=B parent=A]
    A --> ASM[Traza ensamblada por traceId]
    B --> ASM
    ASM --> OUT[traceId T con spans de service-a y service-b]
    classDef c fill:#0F2A3F,stroke:#14B8A6,color:#fff;
    class A,B,ASM c;
```


---

<!-- deck-preview -->
## 🎞️ Presentación

<p align="center">
  <a href="documentacion/DISTRIBUTED-TRACING.pdf">
    <img width="70%" src="documentacion/imagenes/deck-preview.png" alt="Deck (primera slide)">
  </a>
</p>

> Deck completo (8 páginas) en [`DISTRIBUTED-TRACING.pdf`](documentacion/DISTRIBUTED-TRACING.pdf).
