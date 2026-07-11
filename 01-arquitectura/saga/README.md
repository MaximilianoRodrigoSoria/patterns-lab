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
  <img src="https://img.shields.io/badge/Patterns_Lab-01%C2%B7Arquitectura-02ECB6?style=flat-square&labelColor=1A1C1F" alt="Categoría">
  <img src="https://img.shields.io/badge/Postman-Collection-06C69C?style=flat-square&logo=postman&logoColor=white&labelColor=1A1C1F" alt="Postman">
  <img src="https://img.shields.io/badge/Deck-8_páginas-06C69C?style=flat-square&logo=microsoftpowerpoint&logoColor=white&labelColor=1A1C1F" alt="Deck">
</p>

# Saga — transacciones distribuidas con compensaciones

> Módulo **piloto** del *Software Architecture Lab* y plantilla de referencia. Demuestra
> **un único concepto**: cómo mantener la consistencia de una operación que abarca varios
> servicios **sin un commit distribuido (2PC)**, modelándola como una secuencia de
> transacciones locales, cada una con su **compensación**.

**Categoría:** arquitectura
**Stack:** Spring Boot 3 · Java 21 · Docker Compose (orquestación en memoria, sin infraestructura externa)
**Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)

---

## Conceptos clave

| Término | Significado |
|---|---|
| **Saga** | Secuencia de transacciones locales; si una falla, se compensan las anteriores. |
| **Transacción compensatoria** | Acción que deshace el efecto de un paso ya completado (ej. reembolsar un pago). |
| **Orquestación** | Un coordinador central dirige los pasos (este módulo). |
| **Coreografía** | Cada servicio reacciona a eventos, sin coordinador central (alternativa). |
| **Consistencia eventual** | El sistema converge a un estado consistente, no de forma atómica e inmediata. |

---

## 1. ¿Qué problema resuelve?

Una operación de negocio (crear un pedido) toca varios servicios: pago, inventario, envío.
Cada uno tiene **su propia base de datos**, así que no existe una transacción ACID única que
abarque a todos. Si el envío falla después de haber cobrado y reservado stock, hay que
**deshacer** lo hecho. La saga coordina esa secuencia y, ante un fallo, ejecuta las
compensaciones necesarias para no dejar el sistema inconsistente (cobrado pero sin envío).

## 2. ¿Cuándo utilizarlo?

- Transacciones que **cruzan varios servicios o bases de datos** (microservicios).
- Cuando **no** se puede o no se quiere usar un commit distribuido (2PC) por su costo,
  bloqueos y acoplamiento.
- Operaciones largas que toleran **consistencia eventual** (segundos, no milisegundos).
- Cuando cada paso tiene una **compensación** clara y factible (reembolso, liberar stock).

## 3. ¿Cuándo NO utilizarlo?

- Cuando todo ocurre dentro de **un solo servicio y una sola base**: una transacción ACID
  local es más simple y correcta.
- Cuando algún paso **no es compensable** (efecto irreversible sin vuelta atrás razonable).
- Cuando el negocio exige **atomicidad estricta e inmediata** (no admite estados intermedios).
- Si la complejidad de coordinar y compensar supera el beneficio (pocos pasos, bajo volumen).

## 4. ¿Qué alternativas existen?

- **2PC / commit distribuido (XA):** atómico pero con bloqueos, mala escalabilidad y
  acoplamiento; poco usado en microservicios modernos.
- **Saga por coreografía:** sin orquestador; cada servicio publica y consume eventos
  (menos acoplamiento central, más difícil de seguir el flujo global).
- **Outbox + event-driven:** para publicar eventos de forma confiable (complementa a la saga).
- **Transacción local única:** si el diseño permite colapsar todo en un solo servicio.

## 5. ¿Cómo funciona internamente?

Este módulo implementa una saga **por orquestación**:

```
SagaOrchestrator.run(context):
  para cada paso [payment → inventory → shipping]:
     ejecutar(paso)         → si OK, apilar en "completados"
                            → si FALLA: compensar los "completados" en orden INVERSO y salir
  si no hubo fallo → CONFIRMED
  si hubo fallo    → REVERTED (+ paso que falló)
```

Las compensaciones se ejecutan en **orden inverso** (LIFO): si falla `shipping`, se compensa
primero `inventory` (liberar stock) y luego `payment` (reembolsar). Diagrama de secuencia en
[`documentacion/Diagrama.mmd`](./documentacion/Diagrama.mmd).

Piezas: [`SagaStep`](./backend/src/main/java/com/ar/laboratory/saga/engine/SagaStep.java)
(execute/compensate), [`SagaOrchestrator`](./backend/src/main/java/com/ar/laboratory/saga/engine/SagaOrchestrator.java),
y los pasos [`payment`](./backend/src/main/java/com/ar/laboratory/saga/steps/ReservePaymentStep.java),
[`inventory`](./backend/src/main/java/com/ar/laboratory/saga/steps/ReserveInventoryStep.java),
[`shipping`](./backend/src/main/java/com/ar/laboratory/saga/steps/ScheduleShippingStep.java).

## 6. Implementación paso a paso

1. Definir el contrato [`SagaStep`](./backend/src/main/java/com/ar/laboratory/saga/engine/SagaStep.java)
   con `execute()` y `compensate()`.
2. Implementar cada paso como un `@Component` con su `@Order` (define la secuencia).
3. El orquestador recorre los pasos, apila los completados y compensa en reversa ante un fallo.
4. `SagaConfig` arma el orquestador con la lista de pasos ordenada por Spring.
5. `OrderController` expone `POST /api/v1/orders` y devuelve la **traza** (qué se ejecutó y
   qué se compensó), ideal para visualizar el patrón.

> La demo es en memoria (sin DB ni mensajería) para no opacar el concepto. En un sistema
> real, cada paso llamaría a un servicio distinto y la saga persistiría su estado.

## 7. Ejecución local con Docker Compose

```bash
cd patterns-lab/01-arquitectura/saga
docker compose up --build      # API en :8080

# Caso feliz -> CONFIRMED
curl -X POST localhost:8080/api/v1/orders -H 'Content-Type: application/json' \
     -d '{"amount":1500,"items":3}'

# Fallo en inventory -> compensa payment -> REVERTED
curl -X POST localhost:8080/api/v1/orders -H 'Content-Type: application/json' \
     -d '{"amount":1500,"items":3,"failAt":"inventory"}'
```

Respuesta del caso con fallo (resumida):

```json
{
  "orderId": "ORD-1a2b3c4d",
  "status": "REVERTED",
  "failedStep": "inventory",
  "trace": [
    "Pago reservado por $1500",
    "FALLO en 'inventory': sin stock suficiente (fallo simulado)",
    "COMPENSACION: pago reembolsado por $1500"
  ]
}
```

## 8. Ventajas y desventajas

**Ventajas**
- Consistencia entre servicios sin bloqueos ni 2PC; escala mejor en microservicios.
- Cada servicio conserva su autonomía y su propia base de datos.
- La orquestación centraliza y hace explícito el flujo (fácil de seguir y auditar).

**Desventajas**
- Consistencia **eventual**: existen estados intermedios visibles.
- Hay que **diseñar y mantener una compensación** por cada paso.
- Mayor complejidad: manejo de fallos, idempotencia y reintentos.
- El orquestador puede volverse un punto central de acoplamiento si crece sin control.

## 9. Trade-offs

Se **gana** escalabilidad, autonomía de servicios y ausencia de bloqueos distribuidos. Se
**resigna** la atomicidad inmediata: se acepta consistencia eventual y el costo de escribir
compensaciones correctas e idempotentes. Orquestación vs. coreografía es a su vez un
trade-off: claridad y control central frente a menor acoplamiento y flujo distribuido.

## 10. Referencias

- Chris Richardson — *Pattern: Saga*: https://microservices.io/patterns/data/saga.html
- Microsoft — *Saga distributed transactions pattern*: https://learn.microsoft.com/azure/architecture/reference-architectures/saga/saga
- Hector Garcia-Molina & Kenneth Salem — *Sagas* (1987), paper fundacional.
- Baeldung — *Saga Pattern in Microservices*: https://www.baeldung.com/cs/saga-pattern-microservices

---

## Estructura de esta carpeta

```text
saga/
├── README.md
├── docker-compose.yml
├── backend/
│   ├── build.gradle · Dockerfile · settings.gradle
│   └── src/main/java/com/ar/laboratory/saga/
│       ├── SagaApplication.java
│       ├── api/         # OrderController + CreateOrderRequest
│       ├── engine/      # SagaStep, SagaContext, SagaResult, SagaOrchestrator, SagaConfig
│       └── steps/       # ReservePaymentStep, ReserveInventoryStep, ScheduleShippingStep
├── documentacion/
│   ├── SAGA.pptx
│   ├── ADR.md
│   └── Diagrama.mmd
└── extras/
    └── postman_collection.json
```


---

<!-- diagrama-mermaid -->
## 📊 Diagrama

```mermaid
%% Saga orquestada: caso feliz y compensacion ante fallo en shipping
%% Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256
%% LinkedIn: https://www.linkedin.com/in/soriamaximilianorodrigo/
sequenceDiagram
    autonumber
    participant Cliente
    participant Orq as SagaOrchestrator
    participant Pay as payment
    participant Inv as inventory
    participant Ship as shipping

    Cliente->>Orq: POST /api/v1/orders
    Orq->>Pay: execute()
    Pay-->>Orq: OK (pago reservado)
    Orq->>Inv: execute()
    Inv-->>Orq: OK (inventario reservado)
    Orq->>Ship: execute()

    alt Todos los pasos OK
        Ship-->>Orq: OK (envio agendado)
        Orq-->>Cliente: 200 CONFIRMED
    else Falla shipping
        Ship-->>Orq: throw (sin cobertura)
        Note over Orq: compensar en orden INVERSO (LIFO)
        Orq->>Inv: compensate() (liberar inventario)
        Orq->>Pay: compensate() (reembolsar pago)
        Orq-->>Cliente: 200 REVERTED (failedStep=shipping)
    end
```


---

<!-- deck-preview -->
## 🎞️ Presentación

<p align="center">
  <a href="documentacion/SAGA-GEMINIS.pdf">
    <img width="70%" src="documentacion/imagenes/deck-preview.png" alt="Deck (primera slide)">
  </a>
</p>

> Deck completo (8 páginas) en [`SAGA-GEMINIS.pdf`](documentacion/SAGA-GEMINIS.pdf).
