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
  <img src="https://img.shields.io/badge/Patterns_Lab-03%C2%B7Integración-02ECB6?style=flat-square&labelColor=1A1C1F" alt="Categoría">
  <img src="https://img.shields.io/badge/Postman-Collection-06C69C?style=flat-square&logo=postman&logoColor=white&labelColor=1A1C1F" alt="Postman">
  <img src="https://img.shields.io/badge/Deck-8_páginas-06C69C?style=flat-square&logo=microsoftpowerpoint&logoColor=white&labelColor=1A1C1F" alt="Deck">
</p>

# REST vs GraphQL

Módulo del **Patterns-Lab · 03 Integración**. Expone el **mismo dominio** (productos con reviews) de dos formas —REST con forma fija y una API GraphQL-style con selección de campos— para hacer tangible el trade-off.

**Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)

---

## 1. ¿Qué problema resuelve?

REST modela la API como **recursos con forma fija**: el servidor decide qué campos y qué anidamiento devuelve cada endpoint. Eso genera dos fricciones clásicas en el cliente:

- **Over-fetching:** pedís una lista para mostrar solo `id` y `name`, pero te llega el producto completo (descripción, reviews, etc.).
- **Under-fetching (N+1 de red):** para armar una pantalla necesitás varias llamadas encadenadas a distintos recursos.

**GraphQL** invierte el control: hay **un solo endpoint** y el **cliente declara exactamente qué campos** quiere (incluyendo relaciones anidadas), en una sola request. Este módulo compara ambos estilos sobre el mismo grafo de datos.

## 2. ¿Cuándo utilizarlo?

- Clientes heterogéneos (web, mobile, TV) que necesitan **distintas formas** de los mismos datos.
- Vistas que agregan **varias entidades relacionadas** y querés evitar el N+1 de red.
- Frontends que evolucionan rápido y no querés versionar/crear endpoints por cada pantalla.
- Cuando el ancho de banda importa (mobile) y el over-fetching duele.

## 3. ¿Cuándo NO utilizarlo?

- APIs **simples/CRUD** donde REST alcanza y agregar un runtime GraphQL es sobre-ingeniería.
- Cuando necesitás **caching HTTP** trivial por URL (REST + CDN es directo; GraphQL suele ir por POST a un único endpoint).
- Archivos, streaming binario o descargas: REST encaja mejor.
- Equipos sin apetito por el costo operativo de esquema, resolvers y control de complejidad de queries.

## 4. ¿Qué alternativas existen?

- **REST + sparse fieldsets** (`?fields=`, estilo JSON:API) — lo que simula este módulo.
- **BFF** (ver módulo `backend-for-frontend`): un backend por frontend que arma la forma exacta.
- **gRPC** (ver módulo `grpc`): contrato tipado para tráfico interno.
- **OData** — query sobre REST con selección/filtro/expand.

## 5. ¿Cómo funciona? (en este demo)

- `Catalog` guarda en memoria productos con reviews anidadas: un único grafo de datos.
- **REST** (`/rest/products`) devuelve el recurso **completo** con forma fija → over-fetching si querías menos.
- **GraphQL-style** (`/graphql-lite?fields=...`) recibe la lista de campos y **proyecta solo esos** (incluye campos anidados `reviews.*`) en **una sola llamada** → sin over/under-fetching.

> Es una simulación conceptual para mostrar la idea de *field selection*. Un GraphQL real usa `spring-boot-starter-graphql`, un esquema `.graphqls` y *resolvers*.

## 6. Implementación paso a paso

1. `Catalog` expone `all()` / `byId()` sobre datos en memoria (Product + Review).
2. `RestController_` publica `/rest/products` y `/rest/products/{id}` con la entidad completa.
3. `GraphqlLiteController` publica `/graphql-lite?fields=` y en `project()` arma un `Map` solo con los campos pedidos, resolviendo `reviews.*` de forma anidada.
4. `GraphqlLiteControllerTest` verifica que la selección **no** filtra campos de más.

## 7. Ejecución local

```bash
docker compose up --build

# REST (forma fija, over-fetching si solo querías id+name):
curl localhost:8080/rest/products
curl localhost:8080/rest/products/P1

# GraphQL-style (el cliente elige los campos, una sola llamada):
curl "localhost:8080/graphql-lite?fields=id,name"
curl "localhost:8080/graphql-lite?fields=id,name,price,reviews.rating"
```

## 8. Ventajas y desventajas

**GraphQL — Ventajas:** el cliente pide exactamente lo que necesita; una sola request para grafos; esquema fuertemente tipado e introspección; evolución sin versionado.

**GraphQL — Desventajas:** caching HTTP más complejo; riesgo de queries costosas (hay que limitar profundidad/complejidad); N+1 en el resolver si no usás DataLoader; más piezas operativas.

**REST — Ventajas:** simple, cacheable por URL, universal, tooling maduro. **Desventajas:** over/under-fetching, tendencia a proliferar endpoints por vista.

## 9. Trade-offs

- **Control del shape:** servidor (REST) vs cliente (GraphQL).
- **Caching:** fácil por URL (REST) vs a nivel aplicación/persisted queries (GraphQL).
- **Costo:** cero runtime extra (REST) vs esquema + resolvers + governance de queries (GraphQL).
- **No es exclusivo:** patrón usual = REST/gRPC internos + GraphQL o BFF en el borde para componer.

## 10. Referencias

- GraphQL — https://graphql.org/learn/
- Spring for GraphQL — https://docs.spring.io/spring-graphql/reference/
- JSON:API sparse fieldsets — https://jsonapi.org/format/#fetching-sparse-fieldsets
- Módulos relacionados: `backend-for-frontend`, `grpc`, `api-gateway`.


---

<!-- diagrama-mermaid -->
## 📊 Diagrama

```mermaid
%% REST (forma fija) vs GraphQL-style (selección de campos) sobre el mismo dominio
%% Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256
%% LinkedIn: https://www.linkedin.com/in/soriamaximilianorodrigo/
flowchart LR
    subgraph Cliente
      C1[Solo quiero id + name]
    end
    subgraph REST
      R[/rest/products/] -->|producto COMPLETO| OF[Over-fetching: llega todo]
    end
    subgraph GraphQL-style
      G[/graphql-lite?fields=id,name/] -->|solo campos pedidos| OK[Sin over/under-fetching]
    end
    C1 --> R
    C1 --> G
    DATA[(Catalog: Product + reviews)] --- R
    DATA --- G
    classDef c fill:#0F2A3F,stroke:#14B8A6,color:#fff;
    class R,G,DATA,OK,OF c;
```


---

<!-- deck-preview -->
## 🎞️ Presentación

<p align="center">
  <a href="documentacion/REST-VS-GRAPHQL.pdf">
    <img width="70%" src="documentacion/imagenes/deck-preview.png" alt="Deck (primera slide)">
  </a>
</p>

> Deck completo (8 páginas) en [`REST-VS-GRAPHQL.pdf`](documentacion/REST-VS-GRAPHQL.pdf).
