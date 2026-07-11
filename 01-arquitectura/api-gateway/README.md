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

# API Gateway — un único punto de entrada

> Módulo del *Software Architecture Lab*. Demuestra **un único concepto**: poner una puerta
> de entrada delante de varios servicios que **enruta** cada request al servicio correcto y
> concentra las preocupaciones transversales del **borde** (autenticación, logging, límites).

**Categoría:** arquitectura
**Stack:** Spring Boot 3 · RestClient · Java 21 · Docker Compose (gateway + servicios internos en una app)
**Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)

> **Relación con [`backend-for-frontend`](../backend-for-frontend):** el BFF es un gateway
> **especializado por cliente** que además **agrega** datos; el API Gateway es más genérico y
> se centra en enrutar y en las preocupaciones del borde.

---

## Conceptos clave

| Término | Significado |
|---|---|
| **API Gateway** | Punto de entrada único delante de los servicios; enruta y aplica políticas de borde. |
| **Routing** | Reescribir el path público al servicio de destino (`/api/users/5` → users). |
| **Edge concerns** | Auth, rate limiting, CORS, TLS, logging: se resuelven una vez en el gateway. |
| **Servicio interno** | Microservicio no expuesto directamente; solo accesible vía el gateway. |

---

## 1. ¿Qué problema resuelve?

Sin gateway, cada cliente tendría que conocer la dirección de cada microservicio y cada
servicio debería implementar por su cuenta autenticación, CORS, rate limiting y logging. El
API Gateway ofrece **una sola puerta**: los clientes le hablan solo a él, el gateway enruta al
servicio correcto y aplica **una vez** las políticas del borde. Los servicios quedan más
simples y ocultos detrás de la puerta.

## 2. ¿Cuándo utilizarlo?

- Arquitecturas de **microservicios** con varios servicios detrás.
- Cuando se quiere centralizar **auth, rate limiting, CORS, TLS, logging** en el borde.
- Para **desacoplar** a los clientes de la topología interna (que puede cambiar).
- Como lugar para **agregación** ligera, versionado de API y traducción de protocolos.

## 3. ¿Cuándo NO utilizarlo?

- Un **monolito** o un único servicio: no hay nada que enrutar.
- Cuando agregar un salto de red extra no se justifica (latencia, un punto más que operar).
- Si se convierte en un **cuello de botella** o en un "god gateway" con lógica de negocio.

## 4. ¿Qué alternativas existen?

- **Gateways gestionados**: Spring Cloud Gateway, Kong, NGINX, Envoy, AWS API Gateway.
- **Service mesh** (Istio/Linkerd): mueve muchas preocupaciones al sidecar, sin puerta central.
- **BFF**: un gateway por tipo de cliente que además agrega y adapta datos.
- **Cliente que llama directo** a los servicios (solo viable en sistemas muy chicos).

## 5. ¿Cómo funciona internamente?

```
Cliente ──►  [ API Gateway :8080 ]
                 1. ApiKeyFilter (borde): valida X-Api-Key, si no → 401
                 2. RouteTable: /api/users/5 → http://users/internal/users/5
                 3. GatewayController: reenvía con RestClient y devuelve la respuesta
             ──► servicio users   (interno, no expuesto)
             ──► servicio orders  (interno, no expuesto)
```

La [`RouteTable`](./backend/src/main/java/com/ar/laboratory/apigateway/gateway/RouteTable.java)
reescribe el path; el [`GatewayController`](./backend/src/main/java/com/ar/laboratory/apigateway/gateway/GatewayController.java)
proxea; el [`ApiKeyFilter`](./backend/src/main/java/com/ar/laboratory/apigateway/gateway/ApiKeyFilter.java)
resuelve la auth en el borde. Diagrama en [`documentacion/Diagrama.mmd`](./documentacion/Diagrama.mmd).

## 6. Implementación paso a paso

1. **Servicios internos** simulados (`/internal/users/{id}`, `/internal/orders`).
2. **Tabla de rutas**: mapea prefijos públicos a URLs de destino.
3. **Filtro de borde**: exige `X-Api-Key` para todo `/api/**`.
4. **Proxy**: `GatewayController` reenvía el request resuelto y devuelve la respuesta.
5. En producción, se reemplaza por Spring Cloud Gateway/Kong y los servicios viven aparte.

## 7. Ejecución local con Docker Compose

```bash
cd patterns-lab/01-arquitectura/api-gateway
docker compose up --build      # API en :8080

curl -i localhost:8080/api/users/5                          # 401 (sin API key)
curl -H "X-Api-Key: demo-key" localhost:8080/api/users/5    # enruta a users
curl -H "X-Api-Key: demo-key" "localhost:8080/api/orders?userId=5"
```

## 8. Ventajas y desventajas

**Ventajas**
- Un solo punto de entrada; los clientes no conocen la topología interna.
- Auth, rate limiting, CORS, logging centralizados (una vez, no por servicio).
- Los servicios internos quedan ocultos y más simples.
- Punto natural para versionado, agregación y traducción de protocolos.

**Desventajas**
- Un salto de red extra (latencia) y un componente más que operar.
- Riesgo de **cuello de botella** o de acumular lógica de negocio ("god gateway").
- Punto único de falla si no se lo despliega con alta disponibilidad.

## 9. Trade-offs

Se **gana** simplicidad para los clientes y centralización de las políticas del borde. Se
**resigna** algo de latencia y se suma un componente crítico a operar. La clave es mantener el
gateway **fino** (enrutar y políticas), sin meterle lógica de negocio.

## 10. Referencias

- Chris Richardson — *Pattern: API Gateway*: https://microservices.io/patterns/apigateway.html
- Spring Cloud Gateway: https://docs.spring.io/spring-cloud-gateway/reference/
- Microsoft — *Gateway Routing / Gateway Offloading / Gateway Aggregation* (Azure Architecture Center).
- NGINX — *Microservices API Gateway*.

---

## Estructura de esta carpeta

```text
api-gateway/
├── README.md · docker-compose.yml
├── backend/src/main/java/com/ar/laboratory/apigateway/
│   ├── ApiGatewayApplication.java
│   ├── internal/   # UsersServiceController, OrdersServiceController (servicios simulados)
│   └── gateway/    # RouteTable, GatewayController (proxy), ApiKeyFilter, RestClientConfig
├── documentacion/  # API-GATEWAY.pptx · ADR.md · Diagrama.mmd
└── extras/postman_collection.json
```


---

<!-- diagrama-mermaid -->
## 📊 Diagrama

```mermaid
%% API Gateway: entrada unica, auth de borde y enrutamiento a servicios internos
%% Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256
%% LinkedIn: https://www.linkedin.com/in/soriamaximilianorodrigo/
flowchart LR
    Cli[Cliente]
    subgraph GW[API Gateway :8080]
        F[ApiKeyFilter - valida X-Api-Key]
        RT[RouteTable - reescribe el path]
        PX[GatewayController - proxy]
    end
    U[Servicio users - interno]
    O[Servicio orders - interno]

    Cli -->|X-Api-Key| F
    F -->|ok| RT
    F -->|falta/invalida| X401[401 Unauthorized]
    RT --> PX
    PX -->|/api/users/5| U
    PX -->|/api/orders| O

    classDef gw fill:#0F2A3F,stroke:#14B8A6,color:#fff;
    classDef svc fill:#E6F5F1,stroke:#0D9488,color:#0F2A3F;
    class F,RT,PX gw;
    class U,O svc;
```


---

<!-- deck-preview -->
## 🎞️ Presentación

<p align="center">
  <a href="documentacion/API-GATEWAY.pdf">
    <img width="70%" src="documentacion/imagenes/deck-preview.png" alt="Deck (primera slide)">
  </a>
</p>

> Deck completo (8 páginas) en [`API-GATEWAY.pdf`](documentacion/API-GATEWAY.pdf).
