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

# Circuit Breaker — dejar de golpear lo que ya está caído

> Módulo del *Software Architecture Lab*. Demuestra **un único concepto**: un cortacircuitos
> que, cuando una dependencia falla demasiado, **abre** el circuito y hace **fail-fast** (o va a
> un fallback), evitando castigar a un servicio caído y dándole tiempo a recuperarse.

**Categoría:** resiliencia
**Stack:** Spring Boot 3 · Resilience4j · Java 21 · Docker Compose
**Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)

> **Relación con [`retry`](../retry) y [`fallback`](../fallback):** suelen combinarse — retry
> para fallos transitorios, circuit breaker para fallos sostenidos, y fallback para degradar.

---

## Conceptos clave

| Término | Significado |
|---|---|
| **Circuit Breaker** | Envuelve llamadas y corta el tráfico si la dependencia falla mucho. |
| **CLOSED** | Estado normal: las llamadas pasan; se mide la tasa de fallo. |
| **OPEN** | Se superó el umbral: las llamadas fallan rápido (o van al fallback). |
| **HALF_OPEN** | Tras esperar, deja pasar unas pocas para ver si el servicio se recuperó. |

---

## 1. ¿Qué problema resuelve?

Cuando una dependencia se cae o se pone lenta, seguir llamándola empeora todo: se acumulan
timeouts, se agotan hilos y el fallo se **propaga en cascada** por todo el sistema. El circuit
breaker detecta que la dependencia está fallando y **abre** el circuito: las llamadas siguientes
fallan al instante (fail-fast) o van a un fallback, sin castigar al servicio caído. Después de
un tiempo prueba de nuevo y, si se recuperó, vuelve a la normalidad.

## 2. ¿Cuándo utilizarlo?

- Llamadas a **dependencias remotas** que pueden caerse o degradarse (APIs, DBs, colas).
- Para **evitar fallas en cascada** en microservicios.
- Cuando conviene **fail-fast** en vez de esperar timeouts largos.
- Junto con retry, timeout y fallback como set de resiliencia.

## 3. ¿Cuándo NO utilizarlo?

- Operaciones **locales** y deterministas que no fallan por causas externas.
- Cuando cada fallo debe **propagarse** siempre (no querés enmascararlo con fallback).
- Si un simple retry alcanza y no hay riesgo de cascada.

## 4. ¿Qué alternativas existen?

- **Retry** para fallos transitorios (complementario, no sustituto).
- **Timeout / Time Limiter** para acotar llamadas lentas.
- **Bulkhead** para aislar y limitar la concurrencia.
- **Service mesh** (Istio/Envoy) que ofrece circuit breaking a nivel de red.

## 5. ¿Cómo funciona internamente?

```
CLOSED ──(tasa de fallo ≥ umbral)──► OPEN ──(espera wait-duration)──► HALF_OPEN
   ▲                                                                      │
   └──────────────(las llamadas de prueba van bien)──────────────────────┘
   (si fallan) HALF_OPEN ──► OPEN de nuevo
```

Config (ver `application.yml`): ventana de 5 llamadas, abre con ≥50% de fallo, espera 5s en OPEN
y prueba 2 en HALF_OPEN. El [`PaymentService`](./backend/src/main/java/com/ar/laboratory/circuitbreaker/PaymentService.java)
usa `@CircuitBreaker(name="payment", fallbackMethod="fallback")`. Diagrama en
[`documentacion/Diagrama.mmd`](./documentacion/Diagrama.mmd).

## 6. Implementación paso a paso

1. Dependencias `resilience4j-spring-boot3` + `spring-boot-starter-aop`.
2. Config `resilience4j.circuitbreaker.instances.payment` (umbrales y ventana).
3. Anotar el método con `@CircuitBreaker(name, fallbackMethod)`.
4. Definir el `fallback(...)` con la misma firma + `Throwable`.
5. Exponer el estado (`/cb/state`) y un toggle de falla para la demo.

## 7. Ejecución local con Docker Compose

```bash
cd patterns-lab/02-resiliencia/circuit-breaker
docker compose up --build      # API en :8080

curl localhost:8080/pay/ORD-1                       # cobro OK
curl -X POST "localhost:8080/flaky?fail=true"        # rompe la dependencia
for i in 1 2 3 4 5 6; do curl -s localhost:8080/pay/ORD-$i; echo; done   # aparece el FALLBACK
curl localhost:8080/cb/state                         # OPEN
curl -X POST "localhost:8080/flaky?fail=false"       # se recupera; tras 5s cierra
```

## 8. Ventajas y desventajas

**Ventajas**
- Evita fallas en cascada y agotamiento de recursos.
- Fail-fast: no se esperan timeouts largos contra un servicio caído.
- Le da respiro a la dependencia para recuperarse.
- Combinable con retry, timeout, bulkhead y fallback.

**Desventajas**
- Otro componente a **configurar y afinar** (umbrales, ventanas).
- Mal calibrado, abre de más (falsos positivos) o de menos.
- El fallback puede **ocultar** problemas si no se monitorea.

## 9. Trade-offs

Se **gana** estabilidad del sistema frente a dependencias inestables. Se **resigna** simplicidad
(hay que tunear umbrales) y se acepta que, con el circuito abierto, algunas requests reciben una
respuesta degradada en vez de la real. Es un pilar de la resiliencia en microservicios.

## 10. Referencias

- Martin Fowler — *CircuitBreaker*: https://martinfowler.com/bliki/CircuitBreaker.html
- Resilience4j — *CircuitBreaker*: https://resilience4j.readme.io/docs/circuitbreaker
- Michael Nygard — *Release It!* (patrón original).
- Microsoft — *Circuit Breaker pattern* (Azure Architecture Center).

---

## Estructura de esta carpeta

```text
circuit-breaker/
├── README.md · docker-compose.yml
├── backend/src/main/java/com/ar/laboratory/circuitbreaker/
│   ├── CircuitBreakerApplication.java
│   ├── FlakyClient.java         # dependencia inestable simulada
│   ├── PaymentService.java      # @CircuitBreaker + fallback
│   └── PaymentController.java   # /pay, /cb/state, /flaky
├── documentacion/  # CIRCUIT-BREAKER.pptx · ADR.md · Diagrama.mmd
└── extras/postman_collection.json
```


---

<!-- diagrama-mermaid -->
## 📊 Diagrama

```mermaid
%% Circuit Breaker: transiciones de estado
%% Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256
%% LinkedIn: https://www.linkedin.com/in/soriamaximilianorodrigo/
stateDiagram-v2
    [*] --> CLOSED
    CLOSED --> OPEN: tasa de fallo >= umbral
    OPEN --> HALF_OPEN: pasa wait-duration
    HALF_OPEN --> CLOSED: las pruebas van bien
    HALF_OPEN --> OPEN: las pruebas fallan
    note right of CLOSED: llamadas pasan, se mide el fallo
    note right of OPEN: fail-fast / fallback
    note right of HALF_OPEN: deja pasar unas pocas de prueba
```


---

<!-- deck-preview -->
## 🎞️ Presentación

<p align="center">
  <a href="documentacion/CIRCUIT-BREAKER.pdf">
    <img width="70%" src="documentacion/imagenes/deck-preview.png" alt="Deck (primera slide)">
  </a>
</p>

> Deck completo (8 páginas) en [`CIRCUIT-BREAKER.pdf`](documentacion/CIRCUIT-BREAKER.pdf).
