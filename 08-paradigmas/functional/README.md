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
  <img src="https://img.shields.io/badge/Patterns_Lab-08%C2%B7Paradigmas-02ECB6?style=flat-square&labelColor=1A1C1F" alt="Categoría">
  <img src="https://img.shields.io/badge/Postman-Collection-06C69C?style=flat-square&logo=postman&logoColor=white&labelColor=1A1C1F" alt="Postman">
  <img src="https://img.shields.io/badge/Deck-8_páginas-06C69C?style=flat-square&logo=microsoftpowerpoint&logoColor=white&labelColor=1A1C1F" alt="Deck">
</p>

# Funcional — funciones puras, inmutabilidad y composición

> Módulo del *Software Architecture Lab* · Categoría **08 · Paradigmas de Programación**.
> Demuestra **un paradigma**: la **programación funcional** en Java, que calcula transformando
> **valores inmutables** con **funciones puras** (sin efectos secundarios) que se **componen**.
> Resuelve el mismo problema (total de un carrito con descuentos) que los otros paradigmas.

**Categoría:** paradigmas
**Stack:** Spring Boot 3.3.5 · Java 21 · Gradle · Docker Compose
**Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)

---

## Conceptos clave

| Término | Significado |
|---|---|
| **Función pura** | Mismo input → mismo output, sin efectos secundarios. |
| **Inmutabilidad** | Los datos no se mutan; se crean nuevos valores. |
| **Orden superior** | Funciones que reciben/devuelven funciones (`Function`, `BiFunction`). |
| **Composición** | Encadenar funciones con `andThen`/`compose`. |
| **map/filter/reduce** | Transformar colecciones con `Stream` sin bucles ni mutación. |

---

## 1. ¿Qué problema resuelve?

El mismo cálculo del carrito, pero como una **tubería de transformaciones**: el subtotal sale de
`stream().map(...).reduce(...)`, el descuento y el envío son **funciones puras** que se **componen**
(`applyDiscount.andThen(applyShipping)`). No hay bucles ni variables mutables: se describe el **QUÉ**
(la transformación) en vez del **CÓMO** (los pasos). El resultado es código **testeable** y fácil de
razonar localmente.

## 2. ¿Cuándo utilizarlo?

- Transformaciones de **datos** (pipelines ETL, agregaciones, cálculos).
- Cuando se busca **razonamiento local** y testeo trivial (funciones puras).
- **Concurrencia**: la inmutabilidad elimina condiciones de carrera.
- Lógica que se expresa bien como **composición** de pasos pequeños.

## 3. ¿Cuándo NO utilizarlo?

- Algoritmos intrínsecamente **stateful** (loops de juego, buffers mutables) en hot-paths.
- Dominios que piden **identidad y ciclo de vida** de objetos (mejor POO).
- Cuando el equipo no domina el estilo y la legibilidad sufre.
- Interacción intensa con **efectos** (I/O) sin una estrategia clara para aislarlos.

## 4. ¿Qué alternativas existen? (otros paradigmas)

- **Imperativo/procedural** — pasos que mutan estado (módulo `imperative-procedural`).
- **Orientado a objetos** — objetos con comportamiento (módulo `object-oriented`).
- **Lógico / por reglas** — hechos + reglas e inferencia (módulo `logic-rules`).

## 5. ¿Cómo funciona?

Todo son funciones puras declaradas como campos y compuestas:

```
SUBTOTAL      : List<Item> -> Double     items.stream().map(precio*qty).reduce(0, +)
DISCOUNT      : (Double, Boolean) -> Double   vip ? subtotal*0.10 : 0
APPLY_SHIPPING: Double -> Double         after >= 1000 ? after : after + 50

pipeline = applyDiscount.andThen(APPLY_SHIPPING)
total    = pipeline.apply(subtotal)
```

## 6. Implementación paso a paso

1. Modelar `Item` como **record inmutable**.
2. `SUBTOTAL` como `Function<List<Item>, Double>` con `filter` + `map` + `reduce`.
3. `DISCOUNT` como `BiFunction<Double, Boolean, Double>` (pura).
4. `APPLY_SHIPPING` como `Function<Double, Double>` por umbral.
5. Componer `applyDiscount.andThen(APPLY_SHIPPING)` y aplicar al subtotal.
6. Exponer `GET /total` y `GET /pipeline` en el `CartController`.

## 7. Ejecución local

```bash
cd patterns-lab/08-paradigmas/functional
docker compose up --build      # API en :8080

curl "localhost:8080/total?vip=false"
# {"subtotal":1100.0,"discount":0.0,"afterDiscount":1100.0,"shipping":0.0,"total":1100.0}

curl "localhost:8080/total?vip=true"
# {"subtotal":1100.0,"discount":110.0,"afterDiscount":990.0,"shipping":50.0,"total":1040.0}

curl "localhost:8080/pipeline?vip=true"
# ["SUBTOTAL(items) = ... = 1100.0", ..., "pipeline = applyDiscount.andThen(APPLY_SHIPPING) → 1040.0"]
```

## 8. Ventajas y desventajas

**Ventajas**
- Funciones puras → **testeo y razonamiento** triviales.
- Inmutabilidad → **concurrencia** segura por defecto.
- **Composición** de piezas pequeñas y reutilizables.

**Desventajas**
- Java es funcional "a medias" (verboso frente a lenguajes FP puros).
- Abstracción que puede costar a quien viene de imperativo.
- Manejar **efectos** (I/O) requiere disciplina extra.

## 9. Trade-offs

Se **gana** pureza, testeo, composición y seguridad ante concurrencia; se **resigna** naturalidad
para algoritmos stateful y algo de verbosidad en Java. Regla práctica: funcional para
transformaciones de datos; imperativo/POO donde el estado y la identidad mandan.

## 10. Referencias

- *Structure and Interpretation of Computer Programs* — Abelson & Sussman.
- Java `java.util.function` API: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/function/package-summary.html
- *Java 8 in Action / Modern Java in Action* — Urma, Fusco, Mycroft.

---

## Estructura de esta carpeta

```text
functional/
├── README.md · docker-compose.yml
├── backend/src/main/java/com/ar/laboratory/functional/
│   ├── FunctionalApplication.java
│   ├── Item.java              # record inmutable
│   ├── CartFunctions.java     # funciones puras + streams + composición
│   └── CartController.java     # GET /total, GET /pipeline
├── documentacion/  # FUNCTIONAL.pptx/pdf · ADR.md · Diagrama.mmd
└── extras/postman_collection.json
```


---

<!-- diagrama-mermaid -->
## 📊 Diagrama

```mermaid
%% Funcional: pipeline de funciones puras compuestas sobre datos inmutables
%% Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256
%% LinkedIn: https://www.linkedin.com/in/soriamaximilianorodrigo/
flowchart LR
    ITEMS[items inmutables] -->|map precio x qty| MAP[stream]
    MAP -->|reduce +| SUB[SUBTOTAL]
    SUB -->|applyDiscount s - DISCOUNT| AFTER[afterDiscount]
    AFTER -->|andThen APPLY_SHIPPING| TOTAL[total]
    classDef c fill:#0F2A3F,stroke:#14B8A6,color:#fff;
    class SUB,AFTER,TOTAL c;
```


---

<!-- deck-preview -->
## 🎞️ Presentación

<p align="center">
  <a href="documentacion/FUNCTIONAL.pdf">
    <img width="70%" src="documentacion/imagenes/deck-preview.png" alt="Deck (primera slide)">
  </a>
</p>

> Deck completo (8 páginas) en [`FUNCTIONAL.pdf`](documentacion/FUNCTIONAL.pdf).
