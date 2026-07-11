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

# Fallback — degradar con elegancia en vez de fallar

> Módulo del *Software Architecture Lab*. Demuestra **un único concepto**: cuando la fuente
> primaria falla, devolver una **respuesta alternativa** (datos cacheados, un valor por defecto,
> una versión reducida) para que el usuario reciba algo útil en lugar de un error.

**Categoría:** resiliencia
**Stack:** Spring Boot 3 · Java 21 · Docker Compose
**Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)

> **Relación con [`circuit-breaker`](../circuit-breaker) y [`retry`](../retry):** el fallback es
> la respuesta que se da cuando el retry se agota o el circuito está abierto. Es la "red" final.

---

## Conceptos clave

| Término | Significado |
|---|---|
| **Fallback** | Respuesta alternativa cuando la primaria falla. |
| **Degradación elegante** | Ofrecer una versión reducida en vez de un error total. |
| **Niveles de fallback** | Cadena: personalizado → cache → estático. |
| **Stale-while-error** | Servir datos viejos (cache) mientras la fuente está caída. |

---

## 1. ¿Qué problema resuelve?

Un fallo en una fuente de datos no debería significar un **error total** para el usuario.
Muchas veces alcanza con una respuesta **degradada**: recomendaciones genéricas si el motor
personalizado se cayó, el último precio conocido si el servicio de precios no responde, una
imagen por defecto si el CDN falla. El fallback convierte un 500 en una experiencia aceptable,
priorizando la **disponibilidad** sobre la perfección del dato.

## 2. ¿Cuándo utilizarlo?

- Cuando existe una **alternativa razonable** al dato primario (cache, default, versión reducida).
- Funcionalidades donde **disponibilidad > exactitud** (home, recomendaciones, banners).
- Como red final junto a retry, circuit breaker y time limiter.
- Para servir **stale** (datos viejos) mientras la fuente se recupera.

## 3. ¿Cuándo NO utilizarlo?

- Operaciones donde un dato incorrecto es **peligroso** (saldos, cobros, medicina): mejor fallar.
- Cuando el fallback **oculta** un problema serio sin alertar.
- Si no existe una alternativa con sentido (mejor un error claro).

## 4. ¿Qué alternativas existen?

- **Fail-fast** con un error claro (cuando degradar sería peligroso).
- **Cache** como fuente primaria con TTL (no solo para fallback).
- **Read replicas / réplicas** para leer si el primario cae.
- **Feature flags** para apagar una función no esencial en emergencia.

## 5. ¿Cómo funciona internamente?

```
recommend(user):
  1) primary.recommend(user)  ── OK → source=personalized (y cachea)
                              └─ falla ↓
  2) cache[user] ?            ── hay → source=cache
                              └─ no ↓
  3) top genérico            ── source=static (siempre disponible)
```

El [`RecommendationService`](./backend/src/main/java/com/ar/laboratory/fallback/RecommendationService.java)
implementa esa cadena. Diagrama en [`documentacion/Diagrama.mmd`](./documentacion/Diagrama.mmd).

## 6. Implementación paso a paso

1. Identificar la **fuente primaria** y sus posibles fallos.
2. Definir los **niveles** de fallback (cache, default, versión reducida).
3. Envolver la llamada primaria en un `try/catch` (o `fallbackMethod` de Resilience4j).
4. Cachear las respuestas buenas para poder servir *stale* después.
5. **Monitorear** qué nivel responde: mucho fallback = problema oculto.

## 7. Ejecución local con Docker Compose

```bash
cd patterns-lab/02-resiliencia/fallback
docker compose up --build      # API en :8080

curl "localhost:8080/recommendations?user=maxi"    # source: personalized (cachea)
curl -X POST "localhost:8080/primary/down?value=true"
curl "localhost:8080/recommendations?user=maxi"    # source: cache
curl "localhost:8080/recommendations?user=nuevo"   # source: static
```

## 8. Ventajas y desventajas

**Ventajas**
- Prioriza disponibilidad: algo útil en vez de un error.
- Mejor experiencia ante fallos parciales.
- Combinable con retry y circuit breaker como red final.

**Desventajas**
- Puede servir datos **desactualizados** o menos relevantes.
- Riesgo de **ocultar** problemas si no se monitorea.
- No aplica cuando un dato incorrecto es peligroso.

## 9. Trade-offs

Se **gana** disponibilidad y una experiencia más robusta. Se **resigna** exactitud/frescura del
dato (el fallback puede ser viejo o genérico). La regla: degradar cuando "algo aproximado" es
mejor que "nada", y fallar fuerte cuando la corrección es innegociable.

## 10. Referencias

- Michael Nygard — *Release It!* (Graceful Degradation).
- Resilience4j — *fallbackMethod*: https://resilience4j.readme.io/docs/getting-started-3#fallback
- Google SRE — *Graceful degradation*.
- Netflix Tech Blog — *Fallbacks & degradation*.

---

## Estructura de esta carpeta

```text
fallback/
├── README.md · docker-compose.yml
├── backend/src/main/java/com/ar/laboratory/fallback/
│   ├── FallbackApplication.java
│   ├── PersonalizedRecommender.java   # fuente primaria (puede fallar)
│   ├── RecommendationService.java     # cadena personalized → cache → static
│   └── RecommendationController.java  # /recommendations, /primary/down
├── documentacion/  # FALLBACK.pptx · ADR.md · Diagrama.mmd
└── extras/postman_collection.json
```


---

<!-- diagrama-mermaid -->
## 📊 Diagrama

```mermaid
%% Fallback: cadena de degradacion personalized -> cache -> static
%% Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256
%% LinkedIn: https://www.linkedin.com/in/soriamaximilianorodrigo/
flowchart TD
    A[recommend user] --> B{primaria OK?}
    B -->|si| P[source: personalized + cachea]
    B -->|falla| C{hay cache?}
    C -->|si| CA[source: cache]
    C -->|no| S[source: static]
    classDef ok fill:#E6F5F1,stroke:#0D9488,color:#0F2A3F;
    classDef mid fill:#FFF7ED,stroke:#F59E0B,color:#7C4A03;
    class P ok;
    class CA,S mid;
```


---

<!-- deck-preview -->
## 🎞️ Presentación

<p align="center">
  <a href="documentacion/FALLBACK.pdf">
    <img width="70%" src="documentacion/imagenes/deck-preview.png" alt="Deck (primera slide)">
  </a>
</p>

> Deck completo (8 páginas) en [`FALLBACK.pdf`](documentacion/FALLBACK.pdf).
