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

# Backend for Frontend (BFF) — un backend por tipo de cliente

> Módulo del *Software Architecture Lab*. Demuestra **un único concepto**: crear un backend
> **dedicado a un tipo de cliente** (móvil, web, TV) que **agrega** datos de varios servicios y
> los **adapta** a lo que esa interfaz necesita — una sola llamada, una respuesta a medida.

**Categoría:** arquitectura
**Stack:** Spring Boot 3 · RestClient · Java 21 · Docker Compose (BFF + servicios internos en una app)
**Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)

> **Relación con [`api-gateway`](../api-gateway):** el BFF es un gateway **especializado por
> cliente** que además **compone** datos; el API Gateway es genérico y se centra en enrutar.

---

## Conceptos clave

| Término | Significado |
|---|---|
| **BFF** | Backend hecho a medida de un frontend específico (móvil, web, TV). |
| **Agregación** | Combinar respuestas de varios servicios en una sola. |
| **Tailoring** | Devolver exactamente los campos que la pantalla necesita (ni más ni menos). |
| **Chatty client** | Cliente que hace muchas llamadas: lo que el BFF evita. |

---

## 1. ¿Qué problema resuelve?

Una pantalla móvil suele necesitar datos de varios servicios (usuario, pedidos,
recomendaciones). Si el cliente los pide uno por uno, hace **muchas llamadas** (lento en redes
móviles) y recibe **datos de más** que debe combinar él mismo. El BFF pone un backend por
tipo de cliente que hace esas llamadas del lado del servidor, **agrega** los resultados y
devuelve una respuesta **a medida** de esa pantalla: menos round-trips, menos lógica en el
cliente y libertad para que cada frontend evolucione sin pelearse con los demás.

## 2. ¿Cuándo utilizarlo?

- Varios **clientes con necesidades distintas** (móvil vs. web vs. partners).
- Pantallas que **agregan** datos de múltiples servicios.
- Cuando se quiere **reducir round-trips** y adaptar payloads a cada dispositivo.
- Para **desacoplar** la evolución de cada frontend de la de los servicios.

## 3. ¿Cuándo NO utilizarlo?

- Un **único cliente** con necesidades simples: un API general alcanza.
- Cuando agregaría **duplicación** de BFFs casi idénticos sin valor real.
- Si el BFF empieza a acumular **lógica de negocio** (debe vivir en los servicios).

## 4. ¿Qué alternativas existen?

- **API Gateway con agregación**: agrega en el borde sin un backend por cliente.
- **GraphQL**: el cliente pide exactamente los campos que quiere (un solo endpoint flexible).
- **Cliente orquesta**: hace las llamadas y compone (más simple, pero chatty y acoplado).
- **GraphQL federation / gateway** para componer varios servicios GraphQL.

## 5. ¿Cómo funciona internamente?

```
App móvil ──►  GET /bff/mobile/home?userId=5   (UNA sola llamada)
                    │  el BFF llama en paralelo/secuencia a:
                    ├─ /internal/users/5           → nombre, tier
                    ├─ /internal/orders?userId=5   → pedidos
                    └─ /internal/recommendations   → sugerencias
                    ▼  agrega + adapta
               { greeting, ordersCount, lastOrder, topPicks }   ← a medida de la home
```

El [`MobileHomeController`](./backend/src/main/java/com/ar/laboratory/bff/mobile/MobileHomeController.java)
compone las tres respuestas. Diagrama en [`documentacion/Diagrama.mmd`](./documentacion/Diagrama.mmd).

## 6. Implementación paso a paso

1. **Servicios internos** simulados: users, orders, recommendations.
2. **BFF móvil**: un endpoint `/bff/mobile/home` que llama a los tres con `RestClient`.
3. **Agregación + tailoring**: arma un `MobileHome` compacto (solo lo que la pantalla usa).
4. En producción habría un BFF por cliente (móvil, web) y los servicios vivirían aparte.

## 7. Ejecución local con Docker Compose

```bash
cd patterns-lab/01-arquitectura/backend-for-frontend
docker compose up --build      # API en :8080

curl "localhost:8080/bff/mobile/home?userId=5"
```

Respuesta a medida (una sola llamada agregó tres servicios):

```json
{
  "greeting": "Hola, Maxi 5!",
  "ordersCount": 2,
  "lastOrder": { "id": "ORD-1001", "total": 1500, "status": "DELIVERED" },
  "topPicks": ["Teclado mecanico", "Mouse ergonomico", "Auriculares"]
}
```

## 8. Ventajas y desventajas

**Ventajas**
- Menos round-trips: una llamada en lugar de varias.
- Payloads a medida de cada cliente (menos datos, menos batería/red).
- Cada frontend evoluciona con su BFF, sin pelear con otros clientes.
- Oculta la complejidad de la orquestación al cliente.

**Desventajas**
- Un backend más por cada tipo de cliente (código y despliegue).
- Riesgo de **duplicación** entre BFFs parecidos.
- Puede acumular lógica que debería estar en los servicios.
- Otro salto de red y componente a operar.

## 9. Trade-offs

Se **gana** una experiencia óptima por cliente y menos chatty-ness. Se **resigna** cantidad de
componentes (un BFF por frontend) y se corre el riesgo de duplicar o de meter negocio en el
BFF. GraphQL es una alternativa cuando la flexibilidad del cliente pesa más que el control.

## 10. Referencias

- Sam Newman — *Backends For Frontends*: https://samnewman.io/patterns/architectural/bff/
- Chris Richardson — *Pattern: API Gateway / BFF*: https://microservices.io/patterns/apigateway.html
- Microsoft — *Backends for Frontends pattern* (Azure Architecture Center).
- Netflix / SoundCloud — experiencias de BFF por dispositivo.

---

## Estructura de esta carpeta

```text
backend-for-frontend/
├── README.md · docker-compose.yml
├── backend/src/main/java/com/ar/laboratory/bff/
│   ├── BffApplication.java
│   ├── internal/  # InternalServices (users, orders, recommendations simulados)
│   └── mobile/    # MobileHomeController (agrega + adapta), RestClientConfig
├── documentacion/  # BFF.pptx · ADR.md · Diagrama.mmd
└── extras/postman_collection.json
```


---

<!-- diagrama-mermaid -->
## 📊 Diagrama

```mermaid
%% BFF: una llamada del cliente, el BFF agrega varios servicios y adapta la respuesta
%% Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256
%% LinkedIn: https://www.linkedin.com/in/soriamaximilianorodrigo/
sequenceDiagram
    autonumber
    participant App as App móvil
    participant BFF as BFF móvil
    participant U as users
    participant O as orders
    participant R as recommendations

    App->>BFF: GET /bff/mobile/home?userId=5
    par el BFF orquesta
        BFF->>U: GET /internal/users/5
        U-->>BFF: nombre, tier
    and
        BFF->>O: GET /internal/orders?userId=5
        O-->>BFF: pedidos
    and
        BFF->>R: GET /internal/recommendations?userId=5
        R-->>BFF: sugerencias
    end
    Note over BFF: agrega + adapta a la pantalla
    BFF-->>App: { greeting, ordersCount, lastOrder, topPicks }
```


---

<!-- deck-preview -->
## 🎞️ Presentación

<p align="center">
  <a href="documentacion/BFF.pdf">
    <img width="70%" src="documentacion/imagenes/deck-preview.png" alt="Deck (primera slide)">
  </a>
</p>

> Deck completo (8 páginas) en [`BFF.pdf`](documentacion/BFF.pdf).
