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

# Structured Logging — logs en JSON con MDC

> Módulo del *Software Architecture Lab*. Demuestra **un único concepto**: emitir cada evento de
> log como un **objeto JSON** (no texto libre) con campos fijos (`timestamp`, `level`, `message`)
> y campos de **contexto** tomados del **MDC** (`traceId`, `userId`). Así los logs son
> **buscables y filtrables por campo** en un backend como ELK, Loki o Datadog.

**Categoría:** observabilidad
**Stack:** Spring Boot 3 · Java 21 · Logback + MDC (encoder JSON) · Docker Compose
**Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)

> **Nota:** el encoder JSON usa un **pattern manual** en `logback-spring.xml` (sin la dependencia
> `net.logstash.logback`) para no depender de red. En un proyecto real suele usarse
> `logstash-logback-encoder`, que además maneja bien el escape y campos anidados.

---

## Conceptos clave

| Término | Significado |
|---|---|
| **Structured logging** | Cada log es un objeto (JSON) con campos, no una frase. |
| **MDC** | *Mapped Diagnostic Context*: mapa por hilo con contexto (traceId, userId). |
| **Encoder** | El componente de logback que serializa el evento a JSON. |
| **Campo indexable** | Cada clave del JSON se puede buscar/filtrar/agregar en el backend. |

---

## 1. ¿Qué problema resuelve?

Los logs en **texto libre** (`"order placed for user 42"`) son fáciles de escribir pero difíciles
de explotar: para buscar por usuario o correlacionar por request hay que hacer *regex* frágiles.
El **logging estructurado** emite cada evento como **JSON** con campos nombrados, de modo que el
backend (ELK, Loki, Datadog, Splunk) los **indexa** y podés filtrar por `userId`, agrupar por
`level` o seguir un `traceId` a través de todo el sistema. El **MDC** aporta ese contexto sin
repetirlo en cada llamada a `log`.

## 2. ¿Cuándo utilizarlo?

- Cuando los logs van a un **agregador** que indexa por campo (ELK/Loki/Datadog).
- Para **correlacionar** logs con trazas (mismo `traceId`) y con un usuario (`userId`).
- En **microservicios** y contenedores que emiten a `stdout` y se recolectan centralmente.
- Cuando necesitás **auditoría** o análisis por campos normalizados.

## 3. ¿Cuándo NO utilizarlo?

- En un script/CLI local donde leés los logs a ojo (el texto plano es más cómodo).
- Si no tenés un backend que aproveche el JSON (queda más verboso sin ganancia).
- Cuando el volumen de logs es tan alto que conviene **métricas** en lugar de loguear todo.

## 4. ¿Qué alternativas existen?

- **Texto plano con pattern** (líneas legibles) — simple, poco explotable.
- **Métricas** (ver módulo `metrics`) — agregados numéricos, no eventos con detalle.
- **Trazas** (ver módulos `opentelemetry` / `distributed-tracing`) — el árbol de tiempos.
- **`logstash-logback-encoder`** — la forma "de librería" de emitir JSON (vs. el pattern manual).

## 5. ¿Cómo funciona?

```
OrderService.placeOrder("U-42")
  MDC.put("traceId", ...)   MDC.put("userId", "U-42")
  log.info("order received")   ─► encoder JSON ─►
      {"timestamp":"...","level":"INFO","logger":"...OrderService",
       "traceId":"a1b2...","userId":"U-42","message":"order received"}
  MDC.clear()   (en finally, para no fugar contexto entre requests)
```

El [`OrderService`](./backend/src/main/java/com/ar/laboratory/structuredlogging/OrderService.java)
completa el MDC, loguea y lo limpia. El
[`logback-spring.xml`](./backend/src/main/resources/logback-spring.xml) define el **pattern JSON**
que inyecta los campos del MDC en cada línea. Diagrama en
[`documentacion/Diagrama.mmd`](./documentacion/Diagrama.mmd).

## 6. Implementación paso a paso

1. Configurar un **encoder JSON** en `logback-spring.xml` (pattern manual o `logstash-encoder`).
2. Incluir los campos de **MDC** en el pattern (`%X{traceId}`, `%X{userId}`).
3. Al iniciar la request/operación, poblar el MDC (`MDC.put(...)`).
4. Loguear con los mensajes de negocio de siempre (los campos se agregan solos).
5. **Limpiar** el MDC en un `finally` para no fugar contexto entre requests del mismo hilo.
6. Enviar el `stdout` al agregador (Fluentd/Vector → ELK/Loki/Datadog).

## 7. Ejecución local con Docker Compose

```bash
cd patterns-lab/05-observabilidad/structured-logging
docker compose up --build      # API en :8080

# Dispara la operación: emite 3 líneas JSON con traceId + userId
curl "localhost:8080/order?userId=U-42"

# Mirá la salida del proceso (docker logs): cada línea es un objeto JSON, por ejemplo:
# {"timestamp":"2026-07-07T12:00:00.123-03:00","level":"INFO",
#  "logger":"c.a.l.s.OrderService","traceId":"a1b2c3...","userId":"U-42","message":"order placed"}
```

## 8. Ventajas y desventajas

**Ventajas**
- Logs **buscables/filtrables por campo** (no regex frágiles).
- **Contexto** (traceId/userId) en cada línea sin repetirlo en el código.
- Se **correlaciona** con trazas y facilita auditoría.

**Desventajas**
- Más **verboso** y menos legible a ojo desnudo.
- Requiere un **backend** que indexe para sacarle provecho.
- Riesgo de **fugar contexto** si no se limpia el MDC.

## 9. Trade-offs

Se **gana** explotabilidad (búsqueda, filtrado, correlación, alertas). Se **resigna**
legibilidad humana directa y algo de **volumen/costo** de almacenamiento. El pattern manual es
liviano pero frágil con el escape; `logstash-logback-encoder` es más robusto a cambio de una
dependencia. Regla práctica: JSON estructurado para servicios; texto plano sólo en desarrollo local.

## 10. Referencias

- Logback — *Encoders / PatternLayout*: https://logback.qos.ch/manual/encoders.html
- SLF4J MDC: https://www.slf4j.org/manual.html#mdc
- logstash-logback-encoder: https://github.com/logfellow/logstash-logback-encoder
- Spring Boot Logging: https://docs.spring.io/spring-boot/reference/features/logging.html

---

## Estructura de esta carpeta

```text
structured-logging/
├── README.md · docker-compose.yml
├── backend/
│   ├── src/main/resources/logback-spring.xml   # encoder JSON (pattern + MDC)
│   └── src/main/java/com/ar/laboratory/structuredlogging/
│       ├── StructuredLoggingApplication.java
│       ├── OrderService.java     # completa MDC (traceId, userId), loguea, limpia
│       └── OrderController.java    # GET /order
├── documentacion/  # STRUCTURED-LOGGING.pptx · ADR.md · Diagrama.mmd
└── extras/postman_collection.json
```


---

<!-- diagrama-mermaid -->
## 📊 Diagrama

```mermaid
%% Structured Logging: el MDC aporta contexto y el encoder emite cada evento como JSON
%% Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256
%% LinkedIn: https://www.linkedin.com/in/soriamaximilianorodrigo/
flowchart LR
    REQ[GET /order userId=U-42] --> SVC[OrderService]
    SVC -->|MDC.put traceId, userId| MDC[(MDC por hilo)]
    SVC -->|log.info order placed| ENC[Encoder JSON - logback]
    MDC --> ENC
    ENC --> OUT[Linea JSON: timestamp, level, message, traceId, userId]
    OUT --> AGG[Agregador: ELK / Loki / Datadog]
    classDef c fill:#0F2A3F,stroke:#14B8A6,color:#fff;
    class SVC,ENC,MDC c;
```


---

<!-- deck-preview -->
## 🎞️ Presentación

<p align="center">
  <a href="documentacion/STRUCTURED-LOGGING.pdf">
    <img width="70%" src="documentacion/imagenes/deck-preview.png" alt="Deck (primera slide)">
  </a>
</p>

> Deck completo (8 páginas) en [`STRUCTURED-LOGGING.pdf`](documentacion/STRUCTURED-LOGGING.pdf).
