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

# Correlation ID — un identificador por request, de punta a punta

> Módulo del *Software Architecture Lab*. Demuestra **un único concepto**: cómo asignar un
> identificador único a cada request, propagarlo a **todas** sus trazas mediante el MDC y
> reenviarlo a los servicios **downstream**, para poder reconstruir el recorrido completo
> de una operación a través de varios microservicios.

**Categoría:** observabilidad
**Stack:** Spring Boot 3 · SLF4J/Logback (MDC) · RestClient · Java 21 · Docker Compose
**Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)

> **Relación con [`aop-logging`](../../07-aop/aop-logging):** son complementarios. El **commonLogging**
> (AOP) decide *qué* se loguea (request/response/exception); el **correlation-id** garantiza
> que todas esas trazas de una misma request compartan un mismo `id` y que ese `id` viaje a
> los demás servicios. Juntos permiten seguir una operación completa en el agregador de logs.

---

## Conceptos clave

| Término | Significado |
|---|---|
| **Correlation ID** | Identificador único que acompaña a una request durante toda su vida. |
| **MDC** (Mapped Diagnostic Context) | Mapa por-hilo de SLF4J; lo que se pone ahí aparece en cada log de ese hilo. |
| **Propagación** | Reenviar el id a los servicios downstream (aquí, vía header HTTP). |
| **`X-Correlation-Id`** | Header HTTP, estándar de facto, que transporta el id entre servicios. |

---

## 1. ¿Qué problema resuelve?

En un sistema distribuido, una sola acción del usuario genera decenas de líneas de log
repartidas entre varios servicios e hilos. Sin un hilo conductor, es imposible saber qué
logs pertenecen a **la misma** request. El correlation-id da a cada request un identificador
único que aparece en **todas** sus trazas, permitiendo filtrar por ese id y ver la operación
completa de punta a punta.

## 2. ¿Cuándo utilizarlo?

- Prácticamente **siempre** en microservicios y APIs: es el mínimo de observabilidad.
- Cuando se necesita **soporte y diagnóstico**: un usuario reporta un error y se pide "el id".
- Como base para **tracing** distribuido antes de adoptar OpenTelemetry completo.
- Cuando varios servicios colaboran en una misma operación de negocio.

## 3. ¿Cuándo NO utilizarlo?

- En un script o CLI de un solo proceso sin concurrencia ni llamadas externas (aporta poco).
- Cuando ya se usa **tracing completo** (OpenTelemetry / W3C `traceparent`), que incluye el
  correlation-id como parte del contexto: ahí conviene alinearse con el `traceId` estándar en
  lugar de mantener un id propio en paralelo.

## 4. ¿Qué alternativas existen?

- **OpenTelemetry / Micrometer Tracing** con `traceId`/`spanId` (W3C Trace Context): superset
  del correlation-id, con propagación e instrumentación automática.
- **Spring Cloud Sleuth** (predecesor, hoy integrado en Micrometer Tracing).
- **Header `traceparent`** estándar del W3C en lugar de `X-Correlation-Id` propio.
- Este módulo es la versión **mínima y explícita**: ideal para entender el mecanismo antes de
  adoptar una solución de tracing completa.

## 5. ¿Cómo funciona internamente?

```
Cliente ──(X-Correlation-Id? )──► [CorrelationIdFilter]
                                      1. lee el header o genera un UUID
                                      2. MDC.put("correlationId", id)
                                      3. response header X-Correlation-Id = id
                                   ► Controller / Service  → logs con [id]
                                      RestClient interceptor:
                                      lee MDC → agrega X-Correlation-Id a la llamada saliente
                                   ► Servicio downstream    → su filtro repone el MISMO id
                                   finally: MDC.remove(...)  (evita fugas entre requests del pool)
```

El patrón de Logback imprime el id con `%X{correlationId}`. Diagrama de secuencia en
[`documentacion/Diagrama.mmd`](./documentacion/Diagrama.mmd).

> **Cuidado con el thread pool:** el MDC es *por hilo*. Como los hilos se reciclan, **hay que
> limpiar el MDC** al terminar la request (lo hace el `finally` del filtro). Si trabajás con
> hilos asíncronos o reactivos, el MDC no se propaga solo: hay que pasarlo explícitamente.

## 6. Implementación paso a paso

1. **Constantes** [`CorrelationId`](./backend/src/main/java/com/ar/laboratory/correlationid/shared/correlation/CorrelationId.java):
   clave de MDC (`correlationId`) y nombre del header (`X-Correlation-Id`).
2. **Filtro** [`CorrelationIdFilter`](./backend/src/main/java/com/ar/laboratory/correlationid/shared/correlation/CorrelationIdFilter.java)
   (`OncePerRequestFilter`, `HIGHEST_PRECEDENCE`): resuelve el id, lo pone en el MDC y en la
   respuesta, y limpia el MDC en el `finally`.
3. **Patrón de log** [`logback-spring.xml`](./backend/src/main/resources/logback-spring.xml):
   incluye `[%X{correlationId:-no-correlation}]`.
4. **Propagación downstream** [`DownstreamClientConfig`](./backend/src/main/java/com/ar/laboratory/correlationid/shared/correlation/DownstreamClientConfig.java):
   un `RestClient` con un interceptor que reinyecta el id en cada llamada saliente.
5. **Ejemplo:** `OrderController` → llama a `InventoryController` (downstream); las tres
   trazas comparten el mismo id.

## 7. Ejecución local con Docker Compose

```bash
cd patterns-lab/05-observabilidad/correlation-id
docker compose up --build      # API en :8080

# id autogenerado por el servicio:
curl -i -X POST http://localhost:8080/api/v1/orders

# id provisto por el cliente (se respeta):
curl -i -X POST http://localhost:8080/api/v1/orders -H "X-Correlation-Id: mi-trace-123"
```

En la consola, las tres líneas comparten el mismo id y la respuesta trae el header
`X-Correlation-Id`:

```text
10:22:01.101 INFO  [mi-trace-123] c.a.l.c.example.OrderController     - Creando pedido
10:22:01.140 INFO  [mi-trace-123] c.a.l.c.example.InventoryController - Consultando stock en el servicio de inventario
10:22:01.155 INFO  [mi-trace-123] c.a.l.c.example.OrderController     - Pedido creado; stock disponible=7
```

## 8. Ventajas y desventajas

**Ventajas**
- Diagnóstico y soporte drásticamente más simples (filtrar por un id).
- Mínimo costo y complejidad; base para tracing más avanzado.
- Estándar de facto (`X-Correlation-Id`), interoperable entre servicios.

**Desventajas**
- Hay que **limpiar el MDC** siempre, o se filtran ids entre requests del pool.
- No se propaga solo a hilos async/reactivos: requiere trabajo extra.
- Cada servicio debe implementar el filtro (o compartir una librería común).

## 9. Trade-offs

Se **gana** trazabilidad de extremo a extremo con muy poco código. Se **resigna** la
instrumentación automática y la riqueza (spans, tiempos, dependencias) que sí ofrece un
sistema de tracing completo como OpenTelemetry; el correlation-id es el primer escalón, no
el destino final.

## 10. Referencias

- SLF4J — *MDC (Mapped Diagnostic Context)*: https://www.slf4j.org/manual.html#mdc
- Logback — *MDC*: https://logback.qos.ch/manual/mdc.html
- W3C — *Trace Context (`traceparent`)*: https://www.w3.org/TR/trace-context/
- Spring — *RestClient*: https://docs.spring.io/spring-framework/reference/integration/rest-clients.html#rest-restclient
- Micrometer Tracing: https://docs.micrometer.io/tracing/reference/

---

## Estructura de esta carpeta

```text
correlation-id/
├── README.md
├── docker-compose.yml
├── backend/
│   ├── build.gradle · Dockerfile · settings.gradle
│   └── src/main/java/com/ar/laboratory/correlationid/
│       ├── CorrelationIdApplication.java
│       ├── example/            # OrderController + InventoryController (downstream)
│       └── shared/correlation/ # CorrelationId, CorrelationIdFilter, DownstreamClientConfig
│   └── src/main/resources/     # application.yml + logback-spring.xml (%X{correlationId})
├── documentacion/
│   ├── CORRELATION-ID.pptx
│   ├── ADR.md
│   └── Diagrama.mmd
└── extras/
    └── postman_collection.json
```


---

<!-- diagrama-mermaid -->
## 📊 Diagrama

```mermaid
%% Propagacion del correlation-id de punta a punta
%% Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256
%% LinkedIn: https://www.linkedin.com/in/soriamaximilianorodrigo/
sequenceDiagram
    autonumber
    participant Cliente
    participant Filter as CorrelationIdFilter
    participant Order as OrderController
    participant RC as RestClient (interceptor)
    participant Inv as InventoryController (downstream)

    Cliente->>Filter: POST /api/v1/orders (X-Correlation-Id?)
    Note over Filter: id = header o UUID nuevo<br/>MDC.put(correlationId, id)<br/>response header = id
    Filter->>Order: doFilter
    Order-->>Order: log "Creando pedido" [id]
    Order->>RC: GET /internal/inventory
    Note over RC: lee MDC y agrega<br/>X-Correlation-Id = id
    RC->>Inv: GET /internal/inventory (X-Correlation-Id: id)
    Note over Inv: su filtro repone el MISMO id en el MDC
    Inv-->>Inv: log "Consultando stock" [id]
    Inv-->>Order: 200 {available:7}
    Order-->>Order: log "Pedido creado" [id]
    Order-->>Filter: 200 CREATED
    Note over Filter: finally: MDC.remove(correlationId)
    Filter-->>Cliente: 200 (header X-Correlation-Id: id)
```


---

<!-- deck-preview -->
## 🎞️ Presentación

<p align="center">
  <a href="documentacion/CORRELATION-ID.pdf">
    <img width="70%" src="documentacion/imagenes/deck-preview.png" alt="Deck (primera slide)">
  </a>
</p>

> Deck completo (8 páginas) en [`CORRELATION-ID.pdf`](documentacion/CORRELATION-ID.pdf).
