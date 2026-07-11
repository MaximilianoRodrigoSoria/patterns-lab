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

# Metaprogramming — reflection y anotaciones custom en runtime

> Módulo del *Software Architecture Lab*, categoría **08 · Paradigmas de Programación**. Demuestra
> **un único paradigma**: un programa que **inspecciona y manipula** otros tipos en tiempo de
> ejecución con **reflection** (`java.lang.reflect`) y una **anotación custom** (`@Describe`), para
> generar un schema dinámico e invocar métodos por nombre.

**Categoría:** paradigmas
**Stack:** Spring Boot 3.3.5 · Java 21 · Reflection · Anotaciones custom · Docker Compose
**Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)

---

## Conceptos clave

| Término | Significado |
|---|---|
| **Metaprogramación** | Programas que tratan a otros programas (o a sí mismos) como datos. |
| **Reflection** | API para inspeccionar clases/campos/métodos en runtime (`java.lang.reflect`). |
| **Anotación custom** | Metadata adjunta al código; con `RUNTIME` la lee reflection. |
| **Dynamic dispatch** | Invocar un método resuelto por nombre en runtime, no en compilación. |

---

## 1. ¿Qué problema resuelve?

Cuando el comportamiento debe derivarse de la **estructura** de los tipos (campos, métodos,
anotaciones) —generar un schema, serializar a JSON, mapear a tablas, rutear a un método— escribirlo
**a mano por cada clase** no escala. La metaprogramación permite **descubrir** esa estructura en
runtime y actuar de forma **genérica**. Es lo que hacen Spring, Jackson y JPA por debajo.

## 2. ¿Cuándo utilizarlo?

- Construir **frameworks/librerías** genéricos (serializadores, mappers, DI, validadores).
- Generar **metadata dinámica** (schemas, formularios, documentación) desde el código.
- **Plugins** o ruteo donde el tipo/método se decide por **datos** (config, request).
- Interoperar con código **desconocido en compilación**.

## 3. ¿Cuándo NO utilizarlo?

- Lógica de **aplicación** normal: el código explícito es más claro y rápido.
- Rutas **calientes** de performance (reflection tiene overhead).
- Entornos **GraalVM native / módulos** sin configurar (reflection necesita hints).

## 4. ¿Qué alternativas existen?

- **Código explícito** por clase (simple, no generaliza).
- **Annotation processors** (compile-time, APT): generan código en compilación (más seguro/rápido).
- **Codegen / bytecode** (ASM, ByteBuddy): potente y complejo.
- **`MethodHandles` / `VarHandle`**: alternativa más rápida a reflection clásica.

## 5. ¿Cómo funciona internamente?

```
Product.class (@Describe en tipo, campos, métodos)
        │  getDeclaredFields() / getDeclaredMethods() / getAnnotation(Describe.class)
        ▼
Introspector ──► ClassSchema { type, description, fields[], methods[] }   (schema dinámico)
        │  getMethod("priceWithTax").invoke(instancia)
        ▼
resultado  (dynamic dispatch: método resuelto por nombre en runtime)
```

[`Introspector`](./backend/src/main/java/com/ar/laboratory/metaprogramming/Introspector.java) lee la
anotación [`@Describe`](./backend/src/main/java/com/ar/laboratory/metaprogramming/Describe.java)
sobre [`Product`](./backend/src/main/java/com/ar/laboratory/metaprogramming/Product.java). Diagrama
en [`documentacion/Diagrama.mmd`](./documentacion/Diagrama.mmd).

## 6. Implementación paso a paso

1. Definir una **anotación custom** con `@Retention(RUNTIME)` y `@Target` (`@Describe`).
2. **Anotar** la clase de dominio a nivel de tipo, campos y métodos.
3. En el introspector, obtener la `Class<?>` y recorrer **`getDeclaredFields/Methods`**.
4. Leer la metadata con **`getAnnotation(Describe.class)`** y armar el schema.
5. Invocar por nombre con **`getMethod(name).invoke(target)`** (dynamic dispatch).
6. Resolver clases sólo desde una **allow-list** (seguridad).

## 7. Ejecución local con Docker Compose

```bash
cd patterns-lab/08-paradigmas/metaprogramming
docker compose up --build      # API en :8080

# Schema descubierto por reflexión (campos, métodos anotados, campos sensibles)
curl "localhost:8080/introspect?class=Product"

# Invoca un método por su nombre sobre un Product de ejemplo (10000c * 1.21)
curl "localhost:8080/invoke?method=priceWithTax"
# -> { "method": "priceWithTax", "result": 1087790 }
```

## 8. Ventajas y desventajas

**Ventajas**
- Comportamiento **genérico** dirigido por metadata (menos boilerplate).
- Base de los **frameworks** (DI, ORM, serialización).
- **Flexibilidad** en runtime: descubrir tipos/métodos desconocidos.
- Anotaciones como **contrato declarativo**.

**Desventajas**
- **Overhead** frente al acceso directo.
- Rompe la **seguridad de tipos** en compilación (errores recién en runtime).
- **Riesgo de seguridad** si se cargan clases/métodos por nombre desde input.
- Fricción con **módulos** y **GraalVM native**.

## 9. Trade-offs

Se **gana** generalidad y capacidad de framework; se **resigna** velocidad, seguridad de tipos y
simplicidad. Regla práctica: metaprogramación para **librerías/infra**; en la aplicación, código
explícito. Si la generación puede hacerse en **compile-time**, preferir **annotation processors**
(más seguros y rápidos, compatibles con native image).

## 10. Referencias

- Java Reflection API: https://docs.oracle.com/javase/tutorial/reflect/
- `java.lang.reflect` (Javadoc): https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/lang/reflect/package-summary.html
- Anotaciones — *Java Tutorial*: https://docs.oracle.com/javase/tutorial/java/annotations/
- Pluggable Annotation Processing (JSR 269): https://docs.oracle.com/en/java/javase/21/docs/api/java.compiler/javax/annotation/processing/package-summary.html

---

## Estructura de esta carpeta

```text
metaprogramming/
├── README.md · docker-compose.yml
├── backend/
│   └── src/main/java/com/ar/laboratory/metaprogramming/
│       ├── MetaprogrammingApplication.java
│       ├── Describe.java              # anotación custom @Describe (RUNTIME)
│       ├── Product.java               # clase de dominio anotada
│       ├── Introspector.java          # reflection: schema + invoke por nombre
│       └── IntrospectController.java  # /introspect, /invoke (con allow-list)
├── documentacion/  # METAPROGRAMMING.pptx · ADR.md · Diagrama.mmd
└── extras/postman_collection.json
```


---

<!-- diagrama-mermaid -->
## 📊 Diagrama

```mermaid
%% Metaprogramación: reflection lee anotaciones @Describe en runtime y arma schema / invoca por nombre
%% Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256
%% LinkedIn: https://www.linkedin.com/in/soriamaximilianorodrigo/
flowchart LR
    REQ[GET /introspect class=Product] --> INTRO[Introspector - reflection]
    CLS[Product.class - anotada @Describe] --> INTRO
    INTRO -->|getDeclaredFields| F[campos + metadata]
    INTRO -->|getDeclaredMethods| M[métodos anotados]
    INTRO -->|getAnnotation Describe| A[descripciones]
    F --> SCHEMA[ClassSchema dinámico]
    M --> SCHEMA
    A --> SCHEMA
    INV[GET /invoke method=priceWithTax] -->|getMethod + invoke| CALL[dynamic dispatch]
    classDef c fill:#0F2A3F,stroke:#14B8A6,color:#fff;
    class REQ,INTRO,SCHEMA c;
```


---

<!-- deck-preview -->
## 🎞️ Presentación

<p align="center">
  <a href="documentacion/METAPROGRAMMING.pdf">
    <img width="70%" src="documentacion/imagenes/deck-preview.png" alt="Deck (primera slide)">
  </a>
</p>

> Deck completo (8 páginas) en [`METAPROGRAMMING.pdf`](documentacion/METAPROGRAMMING.pdf).
