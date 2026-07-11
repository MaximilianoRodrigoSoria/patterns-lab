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

# Health Checks — Actuator + HealthIndicator + liveness/readiness

> Módulo del *Software Architecture Lab*. Demuestra **un único concepto**: exponer la **salud**
> del servicio con **Actuator**, un **HealthIndicator custom** y las probes de **liveness** y
> **readiness**, que el orquestador (Kubernetes) usa para **reiniciar** un pod muerto o **sacarlo
> del balanceo** cuando no está listo.

**Categoría:** observabilidad
**Stack:** Spring Boot 3 · Java 21 · Actuator (health + probes) · Docker Compose
**Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)

---

## Conceptos clave

| Término | Significado |
|---|---|
| **HealthIndicator** | Un check que reporta UP/DOWN (y detalles) de una dependencia. |
| **Liveness** | ¿El proceso está vivo? Si falla, el orquestador **reinicia** el pod. |
| **Readiness** | ¿Está listo para tráfico? Si falla, lo **saca del balanceo** (no reinicia). |
| **Health group** | Agrupa indicators bajo una probe (readiness incluye `inventory`). |

---

## 1. ¿Qué problema resuelve?

Un orquestador necesita saber, sin intervención humana, **si un pod debe recibir tráfico** y **si
hay que reiniciarlo**. Un check binario no alcanza: un proceso puede estar **vivo** pero **no
listo** (arrancando, o con una dependencia caída). Los **health checks** separan esos dos ejes:
**liveness** (¿reiniciar?) y **readiness** (¿enrutar tráfico?). Con Actuator y un
**HealthIndicator custom** el servicio reporta el estado real de sus dependencias, y Kubernetes
actúa en consecuencia.

## 2. ¿Cuándo utilizarlo?

- En cualquier servicio desplegado en **Kubernetes** o detrás de un **load balancer**.
- Para **rolling deploys** sin downtime (no enrutar hasta que readiness pase).
- Cuando el servicio depende de **DB/colas/otros servicios** cuya salud condiciona el tráfico.
- Para **auto-recuperación**: reiniciar procesos colgados vía liveness.

## 3. ¿Cuándo NO utilizarlo?

- En un binario **standalone** sin orquestador ni balanceador que consuma las probes.
- Si ponés en la **liveness** chequeos de dependencias externas: un fallo transitorio de la DB
  reiniciaría el pod en loop (eso va en **readiness**, no en liveness).
- Cuando exponer detalles de salud **sin proteger** filtra información sensible (cuidá el
  `show-details` en producción).

## 4. ¿Qué alternativas existen?

- **Ping TCP / HTTP simple** — sabe si el puerto responde, no la salud real de dependencias.
- **Métricas + alertas** (ver módulo `metrics`) — para monitoreo, no para decisiones del scheduler.
- **Scripts `exec` de Kubernetes** — probes por comando en vez de HTTP.
- **Service discovery health** (Consul/Eureka) — health para el registro de servicios.

## 5. ¿Cómo funciona?

```
/actuator/health            → agrega TODOS los indicators (incluye inventory)
/actuator/health/liveness   → livenessState        (¿reiniciar el pod?)
/actuator/health/readiness  → readinessState + inventory   (¿enrutar tráfico?)

InventoryHealthIndicator:
  warehouse reachable  → UP   (stock disponible)
  warehouse unreachable→ DOWN (no listo para tráfico)  ⇒ readiness DOWN, liveness sigue UP
```

El [`InventoryHealthIndicator`](./backend/src/main/java/com/ar/laboratory/healthchecks/InventoryHealthIndicator.java)
aporta el check `inventory`, incluido en el grupo **readiness** por `application.yml`. Diagrama en
[`documentacion/Diagrama.mmd`](./documentacion/Diagrama.mmd).

## 6. Implementación paso a paso

1. Agregar `spring-boot-starter-actuator` y exponer `health`.
2. Habilitar las probes: `management.endpoint.health.probes.enabled: true`.
3. Definir los **grupos**: `liveness` (livenessState) y `readiness` (readinessState + indicators).
4. Implementar un **`HealthIndicator`** custom que reporte UP/DOWN según una dependencia.
5. Incluir ese indicator en el grupo **readiness** (no en liveness).
6. Configurar en Kubernetes las probes apuntando a `/actuator/health/liveness` y `/readiness`.

## 7. Ejecución local con Docker Compose

```bash
cd patterns-lab/05-observabilidad/health-checks
docker compose up --build      # API en :8080

curl localhost:8080/inventory                    # endpoint de negocio (stock)
curl localhost:8080/actuator/health              # salud global (con detalles)
curl localhost:8080/actuator/health/liveness     # {"status":"UP"}
curl localhost:8080/actuator/health/readiness    # {"status":"UP", incluye inventory}

# Degradá la dependencia y observá que readiness pasa a DOWN pero liveness sigue UP
curl -X POST "localhost:8080/inventory/warehouse?reachable=false"
curl localhost:8080/actuator/health/readiness    # 503 {"status":"DOWN"}
curl localhost:8080/actuator/health/liveness     # sigue {"status":"UP"}  (no se reinicia)
```

## 8. Ventajas y desventajas

**Ventajas**
- Separa **reiniciar** (liveness) de **enrutar** (readiness): decisiones correctas del scheduler.
- **Rolling deploys** sin downtime y **auto-recuperación** de procesos colgados.
- El indicator custom refleja la **salud real** de las dependencias.

**Desventajas**
- Probes mal diseñadas causan **reinicios en loop** o **flapping**.
- Exponer detalles sin proteger puede **filtrar** información.
- Chequeos costosos en la probe agregan **carga** en cada poll.

## 9. Trade-offs

Se **gana** operación autónoma y despliegues sin downtime. Se **resigna** simplicidad: hay que
diseñar bien **qué** va en cada probe. Regla de oro: **liveness** liviana y sólo del proceso;
**readiness** con las dependencias externas. Nunca poner dependencias externas en liveness (un
fallo transitorio reiniciaría el pod sin necesidad).

## 10. Referencias

- Spring Boot Actuator — *Health*: https://docs.spring.io/spring-boot/reference/actuator/endpoints.html#actuator.endpoints.health
- Kubernetes Liveness/Readiness/Startup Probes: https://kubernetes.io/docs/tasks/configure-pod-container/configure-liveness-readiness-startup-probes/
- Spring Boot Kubernetes Probes: https://docs.spring.io/spring-boot/reference/actuator/endpoints.html#actuator.endpoints.kubernetes-probes
- Custom HealthIndicator: https://docs.spring.io/spring-boot/reference/actuator/endpoints.html#actuator.endpoints.health.writing-custom-health-indicators

---

## Estructura de esta carpeta

```text
health-checks/
├── README.md · docker-compose.yml
├── backend/src/main/java/com/ar/laboratory/healthchecks/
│   ├── HealthChecksApplication.java
│   ├── InventoryHealthIndicator.java   # check custom (entra en readiness)
│   └── InventoryController.java          # GET /inventory + toggle de la dependencia
├── documentacion/  # HEALTH-CHECKS.pptx · ADR.md · Diagrama.mmd
└── extras/postman_collection.json
```


---

<!-- diagrama-mermaid -->
## 📊 Diagrama

```mermaid
%% Health Checks: liveness reinicia; readiness (con indicator custom) enruta tráfico
%% Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256
%% LinkedIn: https://www.linkedin.com/in/soriamaximilianorodrigo/
flowchart TD
    K8S[Kubernetes / Load Balancer] -->|poll| LIVE[/actuator/health/liveness/]
    K8S -->|poll| READY[/actuator/health/readiness/]
    LIVE --> LS[livenessState] -->|DOWN| RESTART[Reiniciar el pod]
    READY --> RS[readinessState]
    READY --> IND[InventoryHealthIndicator custom]
    IND -->|warehouse DOWN| OUT[Sacar del balanceo - no reinicia]
    IND -->|warehouse UP| IN[Recibe trafico]
    classDef c fill:#0F2A3F,stroke:#14B8A6,color:#fff;
    class LIVE,READY,IND c;
```


---

<!-- deck-preview -->
## 🎞️ Presentación

<p align="center">
  <a href="documentacion/HEALTH-CHECKS.pdf">
    <img width="70%" src="documentacion/imagenes/deck-preview.png" alt="Deck (primera slide)">
  </a>
</p>

> Deck completo (8 páginas) en [`HEALTH-CHECKS.pdf`](documentacion/HEALTH-CHECKS.pdf).
