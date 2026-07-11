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
  <img src="https://img.shields.io/badge/Patterns_Lab-07%C2%B7AOP-02ECB6?style=flat-square&labelColor=1A1C1F" alt="Categoría">
  <img src="https://img.shields.io/badge/Postman-Collection-06C69C?style=flat-square&logo=postman&logoColor=white&labelColor=1A1C1F" alt="Postman">
  <img src="https://img.shields.io/badge/Deck-8_páginas-06C69C?style=flat-square&logo=microsoftpowerpoint&logoColor=white&labelColor=1A1C1F" alt="Deck">
</p>

# AOP · Caché de métodos — memoización declarativa con `@Cacheable`

> Módulo del *Software Architecture Lab*. Demuestra **un único concepto**: cachear el
> resultado de un método con AOP. Una anotación propia `@Cacheable` marca el método costoso y un
> `@Aspect` con advice `@Around` guarda el resultado por clave (los argumentos) en un
> `ConcurrentHashMap`. La **segunda** llamada con los mismos argumentos devuelve el valor cacheado
> (**cache hit**) sin ejecutar el método. La demo lo hace visible con un `sleep` y un contador.

**Categoría:** 07 · AOP (Programación Orientada a Aspectos)
**Stack:** Spring Boot 3.3.5 · Java 21 · `spring-boot-starter-aop` (AspectJ) · Docker Compose
**Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)

---

## Conceptos clave

| Término | Significado |
|---|---|
| **Advice `@Around`** | Envuelve el método; decide si ejecutarlo (`proceed()`) o no. |
| **Cache hit / miss** | La clave está (hit, no ejecuta) o no está (miss, ejecuta y guarda). |
| **Clave de caché** | Derivada de los argumentos (`Arrays.deepToString(args)`). |
| **Memoización** | Guardar el resultado de una función pura para reusarlo. |

---

## 1. ¿Qué problema resuelve?

Métodos costosos (una query pesada, un cálculo, un llamado remoto) se invocan repetidamente con
los **mismos argumentos** y recalculan siempre lo mismo. Envolver cada uno con lógica de caché
manual (buscar en un mapa, guardar, invalidar) ensucia el código y se repite. AOP permite escribir
esa lógica **una sola vez** en un aspecto y activarla con una anotación `@Cacheable`: la segunda
llamada con los mismos argumentos no ejecuta el método, ahorrando tiempo y recursos.

## 2. ¿Cuándo utilizarlo?

- Métodos **deterministas** (misma entrada → misma salida) y costosos.
- Lecturas frecuentes de datos que cambian poco (catálogos, configuración, referencias).
- Cuando querés reducir latencia y carga sin tocar la lógica de negocio.
- Como *memoización* declarativa de funciones puras.

## 3. ¿Cuándo NO utilizarlo?

- Métodos con **efectos secundarios** o que dependen del tiempo/estado externo.
- Datos que cambian seguido y no tolerás resultados obsoletos (sin invalidación/TTL).
- Argumentos no aptos como clave (mutables, sin `equals`/`hashCode` estable, muy grandes).
- Necesidades reales de caché distribuida (usar Redis/Caffeine + Spring Cache).

## 4. ¿Qué alternativas existen?

- **Spring Cache** (`@Cacheable` de `spring-context`) con Caffeine/Redis/EhCache (producción).
- **Caffeine** directamente (caché local con TTL, tamaño, estadísticas).
- **Redis/Hazelcast** para caché distribuida entre instancias.
- **Memoización manual** con un `Map` (lo que este patrón encapsula).

## 5. ¿Cómo funciona internamente?

```
findById(42)  ──► Proxy Spring AOP
        │
        ├─ @Around CachingAspect.cacheAround()
        │     key = "product::[42]"
        │     ¿cache.contains(key)?
        │        SÍ  → HIT  → return cache.get(key)         (NO ejecuta el método, ~0 ms)
        │        NO  → MISS → result = proceed()  (~1200 ms) → cache.put(key, result) → return
```

El [`CachingAspect`](./backend/src/main/java/com/ar/laboratory/aopcache/shared/CachingAspect.java)
mantiene un `ConcurrentHashMap` y contadores `AtomicLong` de hits/misses. El
[`ProductService`](./backend/src/main/java/com/ar/laboratory/aopcache/example/ProductService.java)
simula el costo con `Thread.sleep(1200)`; el campo `computedAtMillis` de la respuesta permite ver
que un HIT devuelve el mismo timestamp (no recalculó). Diagrama en
[`documentacion/Diagrama.mmd`](./documentacion/Diagrama.mmd).

## 6. Implementación paso a paso

1. Agregar `spring-boot-starter-aop`.
2. Crear la anotación `@Cacheable(namespace)` con `@Retention(RUNTIME)`.
3. Escribir el `@Aspect` con `@Around("@annotation(cacheable)")`.
4. Construir la clave con el namespace + `Arrays.deepToString(joinPoint.getArgs())`.
5. Si la clave está: devolver el valor (HIT). Si no: `proceed()`, guardar y devolver (MISS).
6. Anotar el método costoso con `@Cacheable` y exponer estadísticas en un endpoint.

## 7. Ejecución local con Docker Compose

```bash
cd patterns-lab/07-aop/aop-cache
docker compose up --build      # API en :8080

time curl localhost:8080/api/v1/products/42   # MISS: tarda ~1.2s (ejecuta el método)
time curl localhost:8080/api/v1/products/42   # HIT:  responde al instante (no ejecuta)
curl localhost:8080/api/v1/products/99        # MISS con otra clave
curl localhost:8080/api/v1/cache-stats        # {"hits":1,"misses":2,"entries":2}
```

## 8. Ventajas y desventajas

**Ventajas**
- Ahorra tiempo y recursos en métodos repetidos y costosos.
- Lógica de caché **centralizada**; el negocio queda limpio.
- Activación **declarativa** con una anotación.
- Estadísticas de hit/miss para medir la efectividad.

**Desventajas**
- Sin **invalidación/TTL** en esta demo: el valor cacheado nunca expira.
- Caché **local** (no compartida entre instancias).
- Riesgo de **datos obsoletos** si la fuente cambia.
- La clave por argumentos puede crecer o colisionar si el `toString` no es estable.

## 9. Trade-offs

Se **gana** rendimiento y limpieza; se **resigna** frescura del dato y control fino (TTL, tamaño,
invalidación). Regla práctica: para *demostrar el mecanismo* AOP, este `ConcurrentHashMap` alcanza;
para **producción**, Spring Cache + Caffeine/Redis (con TTL, tamaño y métricas).

## 10. Referencias

- Spring AOP: https://docs.spring.io/spring-framework/reference/core/aop.html
- Spring Cache Abstraction: https://docs.spring.io/spring-framework/reference/integration/cache.html
- Caffeine: https://github.com/ben-manes/caffeine

---

## Estructura de esta carpeta

```text
aop-cache/
├── README.md · docker-compose.yml
├── backend/
│   └── src/main/java/com/ar/laboratory/aopcache/
│       ├── AopCacheApplication.java
│       ├── shared/   # Cacheable · CachingAspect · CacheProperties
│       └── example/  # ProductController · ProductService · ProductResponse
├── documentacion/  # AOP-CACHE.pptx · ADR.md · Diagrama.mmd
└── extras/postman_collection.json
```


---

<!-- diagrama-mermaid -->
## 📊 Diagrama

```mermaid
%% Flujo del aspecto de cache (@Cacheable, advice @Around)
%% Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256
%% LinkedIn: https://www.linkedin.com/in/soriamaximilianorodrigo/
flowchart TD
    A["Cliente<br/>GET /products/42"] --> B["Proxy Spring AOP"]
    B --> C{"Join point:<br/>metodo con @Cacheable"}
    C --> D["@Around CachingAspect<br/>key = 'product::[42]'"]
    D --> E{"key en ConcurrentHashMap?"}
    E -- "SI (HIT)" --> F["return cache.get(key)<br/>NO ejecuta el metodo (~0 ms)<br/>hits++"]
    E -- "NO (MISS)" --> G["proceed(): ejecuta el metodo real<br/>(~1200 ms de sleep)"]
    G --> H["cache.put(key, result)<br/>misses++"]
    H --> I["return result"]
    F --> J["Respuesta (mismo computedAtMillis)"]
    I --> J

    classDef c fill:#0F2A3F,stroke:#14B8A6,color:#fff;
    class A,B,C,D,E,F,G,H,I,J c;
```


---

<!-- deck-preview -->
## 🎞️ Presentación

<p align="center">
  <a href="documentacion/AOP-CACHE.pdf">
    <img width="70%" src="documentacion/imagenes/deck-preview.png" alt="Deck (primera slide)">
  </a>
</p>

> Deck completo (8 páginas) en [`AOP-CACHE.pdf`](documentacion/AOP-CACHE.pdf).
