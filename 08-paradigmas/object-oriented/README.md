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

# Orientado a Objetos (POO) — objetos que colaboran con los 4 pilares

> Módulo del *Software Architecture Lab* · Categoría **08 · Paradigmas de Programación**.
> Demuestra **un paradigma**: la **programación orientada a objetos**, que modela el dominio con
> **objetos que encapsulan estado y comportamiento** y colaboran vía **polimorfismo**. Resuelve el
> mismo problema (total de un carrito con descuentos) que los otros paradigmas.

**Categoría:** paradigmas
**Stack:** Spring Boot 3.3.5 · Java 21 · Gradle · Docker Compose
**Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)

---

## Los 4 pilares en este módulo

| Pilar | Dónde se ve |
|---|---|
| **Abstracción** | La interfaz `Discount` define *qué* hace un descuento, no *cómo*. |
| **Encapsulamiento** | `Cart`/`Item` esconden su estado tras métodos (`lineTotal`, `total`). |
| **Herencia** | `PercentageDiscount` y `FixedDiscount` implementan `Discount`. |
| **Polimorfismo** | `Cart` recorre `List<Discount>` sin conocer el tipo concreto. |

---

## 1. ¿Qué problema resuelve?

El mismo cálculo del carrito, pero modelando el **dominio con objetos**: un `Item` sabe su total de
línea, un `Cart` sabe su total, y los descuentos son **objetos intercambiables** detrás de una
interfaz. Agregar un nuevo tipo de descuento no toca el `Cart`: se crea otra implementación de
`Discount`. La lógica queda **cohesionada** dentro de los objetos que la poseen.

## 2. ¿Cuándo utilizarlo?

- Dominios **ricos** con entidades que tienen estado + comportamiento.
- Cuando se busca **extensibilidad** por polimorfismo (agregar tipos sin tocar el resto).
- Sistemas grandes donde el **encapsulamiento** contiene la complejidad.
- Frameworks y librerías con jerarquías y puntos de extensión.

## 3. ¿Cuándo NO utilizarlo?

- Scripts cortos donde la ceremonia de clases es puro overhead.
- Cálculos **stateless** que se expresan mejor como funciones puras (funcional).
- Cuando la herencia mal usada crea jerarquías rígidas y frágiles.
- Reglas de negocio muy volátiles: un motor de reglas puede ser más flexible.

## 4. ¿Qué alternativas existen? (otros paradigmas)

- **Imperativo/procedural** — pasos que mutan estado (módulo `imperative-procedural`).
- **Funcional** — funciones puras y composición (módulo `functional`).
- **Lógico / por reglas** — hechos + reglas e inferencia (módulo `logic-rules`).

## 5. ¿Cómo funciona?

`Discount` es la abstracción; `PercentageDiscount(0.10)` y `FixedDiscount(200)` la implementan.
`Cart` encapsula `List<Item>` y `List<Discount>` y aplica los descuentos **polimórficamente**:

```
subtotal      = Σ item.lineTotal()
totalDiscount = Σ discount.amountOn(subtotal)   // polimorfismo
afterDiscount = subtotal - totalDiscount
shipping      = afterDiscount >= 1000 ? 0 : 50
total         = afterDiscount + shipping
```

## 6. Implementación paso a paso

1. Definir la **abstracción** `Discount { amountOn(base); label() }`.
2. Implementarla en `PercentageDiscount` (encapsula la tasa) y `FixedDiscount` (monto fijo).
3. Modelar `Item` (record con comportamiento `lineTotal()`).
4. `Cart` encapsula ítems + descuentos y calcula el total recorriendo los descuentos polimórficamente.
5. Exponer `GET /total` y `GET /discounts` en el `CartController`.

## 7. Ejecución local

```bash
cd patterns-lab/08-paradigmas/object-oriented
docker compose up --build      # API en :8080

curl "localhost:8080/total?vip=false"
# {"subtotal":1100.0,"discount":0.0,"afterDiscount":1100.0,"shipping":0.0,"total":1100.0}

curl "localhost:8080/total?vip=true"
# {"subtotal":1100.0,"discount":110.0,"afterDiscount":990.0,"shipping":50.0,"total":1040.0}

curl "localhost:8080/discounts?vip=true"
# ["Descuento 10%"]
```

## 8. Ventajas y desventajas

**Ventajas**
- Modela el dominio de forma natural; alta **cohesión**.
- **Extensible** por polimorfismo (Open/Closed).
- Encapsulamiento contiene la complejidad en objetos.

**Desventajas**
- Más ceremonia y clases que un script imperativo.
- La **herencia** mal aplicada acopla y vuelve rígido.
- Estado mutable en objetos puede complicar la concurrencia.

## 9. Trade-offs

Se **gana** modelado del dominio, extensibilidad y encapsulamiento; se **resigna** simplicidad y, si
se abusa de herencia y estado mutable, testeo y concurrencia. Regla práctica: POO para dominios
ricos; funciones puras para cálculos stateless.

## 10. Referencias

- Gamma et al. — *Design Patterns* (GoF).
- *Effective Java* — Joshua Bloch (composición sobre herencia).
- Oracle — *Object-Oriented Programming Concepts*: https://docs.oracle.com/javase/tutorial/java/concepts/

---

## Estructura de esta carpeta

```text
object-oriented/
├── README.md · docker-compose.yml
├── backend/src/main/java/com/ar/laboratory/objectoriented/
│   ├── ObjectOrientedApplication.java
│   ├── Discount.java · PercentageDiscount.java · FixedDiscount.java   # abstracción + herencia
│   ├── Item.java · Cart.java     # objetos con comportamiento
│   └── CartController.java        # GET /total, GET /discounts
├── documentacion/  # OBJECT-ORIENTED.pptx/pdf · ADR.md · Diagrama.mmd
└── extras/postman_collection.json
```


---

<!-- diagrama-mermaid -->
## 📊 Diagrama

```mermaid
%% POO: Cart usa Item y una jerarquia Discount de forma polimorfica
%% Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256
%% LinkedIn: https://www.linkedin.com/in/soriamaximilianorodrigo/
flowchart TD
    CART[Cart - encapsula items y descuentos] --> ITEM[Item - lineTotal]
    CART --> DISC[interface Discount - amountOn]
    DISC --> PCT[PercentageDiscount]
    DISC --> FIX[FixedDiscount]
    CART -->|subtotal - descuentos + envio| TOTAL[total polimorfico]
    classDef c fill:#0F2A3F,stroke:#14B8A6,color:#fff;
    class CART,DISC,TOTAL c;
```


---

<!-- deck-preview -->
## 🎞️ Presentación

<p align="center">
  <a href="documentacion/OBJECT-ORIENTED.pdf">
    <img width="70%" src="documentacion/imagenes/deck-preview.png" alt="Deck (primera slide)">
  </a>
</p>

> Deck completo (8 páginas) en [`OBJECT-ORIENTED.pdf`](documentacion/OBJECT-ORIENTED.pdf).
