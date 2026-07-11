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

# Bulkhead — aislar en compartimentos para que una fuga no hunda todo

> Módulo del *Software Architecture Lab*. Demuestra **un único concepto**: limitar las llamadas
> **concurrentes** a un recurso (como los mamparos de un barco), para que una dependencia lenta
> no consuma todos los hilos y arrastre al resto del sistema.

**Categoría:** resiliencia
**Stack:** Spring Boot 3 · Resilience4j · Java 21 · Docker Compose
**Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)

> **Relación con [`rate-limiter`](../rate-limiter):** el bulkhead limita **concurrencia**
> (cuántas a la vez); el rate limiter limita **tasa** (cuántas por tiempo). Ejes distintos.

---

## Conceptos clave

| Término | Significado |
|---|---|
| **Bulkhead** | Compartimento que limita las llamadas concurrentes a un recurso. |
| **max-concurrent-calls** | Cuántas llamadas simultáneas se permiten. |
| **Aislamiento** | Un recurso saturado no afecta a los demás. |
| **BulkheadFull** | El rechazo cuando el compartimento está lleno. |

---

## 1. ¿Qué problema resuelve?

Si todas las llamadas comparten un mismo pool de hilos y **una** dependencia se pone lenta, sus
llamadas acaparan todos los hilos y **el resto del sistema se queda sin recursos**: una falla
localizada se vuelve global. El bulkhead pone un **cupo de concurrencia** por recurso: si se
llena, las nuevas llamadas se rechazan al instante, dejando hilos libres para las demás partes.
Igual que los mamparos de un barco, una inundación queda contenida en su compartimento.

## 2. ¿Cuándo utilizarlo?

- Cuando varias dependencias **comparten** el mismo pool de hilos/conexiones.
- Para **aislar** una dependencia inestable y que no arrastre al resto.
- En servicios con **múltiples integraciones** de distinta criticidad.
- Junto a circuit breaker, retry y time limiter.

## 3. ¿Cuándo NO utilizarlo?

- Un único recurso trivial sin riesgo de saturación.
- Cuando el problema es de **tasa** (usar rate limiter) o **latencia** (time limiter).
- Si el cupo mal puesto rechaza tráfico legítimo constantemente.

## 4. ¿Qué alternativas existen?

- **Thread pools separados** por dependencia (bulkhead de tipo *thread-pool*).
- **Rate limiter** para controlar el ritmo en vez de la concurrencia.
- **Conexiones/pools dedicados** por integración (HikariCP por origen).
- **Aislamiento a nivel de proceso/servicio** (desplegar por separado).

## 5. ¿Cómo funciona internamente?

```
max-concurrent-calls = 2
  call A ✓ (en curso)   call B ✓ (en curso)   call C ✗ BULKHEAD_FULL   call D ✗
  ── A termina ──
  call E ✓  ...
```

El [`WorkService`](./backend/src/main/java/com/ar/laboratory/bulkhead/WorkService.java) usa
`@Bulkhead(name="pool", fallbackMethod="fallback")` con `max-concurrent-calls: 2` y
`max-wait-duration: 0` (rechazo inmediato). Diagrama en [`documentacion/Diagrama.mmd`](./documentacion/Diagrama.mmd).

## 6. Implementación paso a paso

1. Dependencias `resilience4j-spring-boot3` + `spring-boot-starter-aop`.
2. Config `resilience4j.bulkhead.instances.pool` (max-concurrent-calls, max-wait-duration).
3. Anotar el método con `@Bulkhead`.
4. Definir `fallback(Throwable)` para cuando el compartimento está lleno.
5. Un bulkhead por dependencia/criticidad; combinar con circuit breaker.

## 7. Ejecución local con Docker Compose

```bash
cd patterns-lab/02-resiliencia/bulkhead
docker compose up --build      # API en :8080

# 5 en paralelo: 2 completan, el resto da BULKHEAD_FULL
for i in 1 2 3 4 5; do curl -s localhost:8080/work & done; wait
```

## 8. Ventajas y desventajas

**Ventajas**
- Aísla fallas: una dependencia lenta no consume todos los hilos.
- Contiene el daño a un compartimento; el resto sigue respondiendo.
- Simple de configurar por recurso.

**Desventajas**
- Otro cupo que dimensionar (muy bajo rechaza legítimo; muy alto no protege).
- Fragmenta la capacidad: hay que repartir bien entre recursos.
- No resuelve tasa ni latencia por sí solo.

## 9. Trade-offs

Se **gana** aislamiento y estabilidad global. Se **resigna** utilización máxima: reservar cupos
por recurso puede dejar capacidad ociosa. El arte está en dimensionar cada compartimento según
la criticidad de la dependencia.

## 10. Referencias

- Resilience4j — *Bulkhead*: https://resilience4j.readme.io/docs/bulkhead
- Michael Nygard — *Release It!* (Bulkheads).
- Microsoft — *Bulkhead pattern* (Azure Architecture Center).
- Netflix Hystrix — *Bulkheading / thread isolation* (histórico).

---

## Estructura de esta carpeta

```text
bulkhead/
├── README.md · docker-compose.yml
├── backend/src/main/java/com/ar/laboratory/bulkhead/
│   ├── BulkheadApplication.java
│   ├── WorkService.java      # @Bulkhead + fallback
│   └── WorkController.java   # /work
├── documentacion/  # BULKHEAD.pptx · ADR.md · Diagrama.mmd
└── extras/postman_collection.json
```


---

<!-- diagrama-mermaid -->
## 📊 Diagrama

```mermaid
%% Bulkhead: cupo de concurrencia; al llenarse, rechaza
%% Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256
%% LinkedIn: https://www.linkedin.com/in/soriamaximilianorodrigo/
flowchart LR
    A[call A - en curso] --> P{compartimento max=2}
    B[call B - en curso] --> P
    C[call C] --> P
    D[call D] --> P
    P -->|hay cupo| OK[procesa]
    P -->|lleno| FULL[BULKHEAD_FULL]
    classDef ok fill:#E6F5F1,stroke:#0D9488,color:#0F2A3F;
    classDef no fill:#FDE7EC,stroke:#E11D48,color:#7F1D1D;
    class OK ok;
    class FULL no;
```


---

<!-- deck-preview -->
## 🎞️ Presentación

<p align="center">
  <a href="documentacion/BULKHEAD.pdf">
    <img width="70%" src="documentacion/imagenes/deck-preview.png" alt="Deck (primera slide)">
  </a>
</p>

> Deck completo (8 páginas) en [`BULKHEAD.pdf`](documentacion/BULKHEAD.pdf).
