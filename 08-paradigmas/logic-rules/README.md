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

# Lógico / por reglas — declarás hechos y reglas; el motor infiere

> Módulo del *Software Architecture Lab* · Categoría **08 · Paradigmas de Programación**.
> Demuestra **un paradigma**: la **programación lógica / declarativa por reglas**. En vez de
> escribir el algoritmo, se declaran **HECHOS** y **REGLAS** (condición → conclusión) y un
> **motor de inferencia** deduce el resultado. Resuelve el mismo problema (total de un carrito con
> descuentos) que los otros paradigmas.

**Categoría:** paradigmas
**Stack:** Spring Boot 3.3.5 · Java 21 · Gradle · Docker Compose
**Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)

---

## Conceptos clave

| Término | Significado |
|---|---|
| **Hecho** | Un dato conocido (`vip=true`, `subtotal=1100`). |
| **Regla** | Condición → conclusión (`si VIP entonces 10%`). |
| **Memoria de trabajo** | El conjunto de hechos, que va creciendo con las deducciones. |
| **Forward chaining** | Encadenar reglas hacia adelante hasta un punto fijo. |
| **Declarativo** | Se declara el QUÉ (las reglas), no el CÓMO (el algoritmo). |

---

## 1. ¿Qué problema resuelve?

El mismo cálculo del carrito, pero **sin escribir el algoritmo**: se declaran reglas de negocio como
datos ("si cliente VIP entonces 10%", "si neto ≥ 1000 entonces envío gratis") y el **motor** las
encadena para inferir el total. Cambiar una política es **agregar o editar una regla**, no reescribir
código de flujo. Es la idea detrás de **Prolog/Datalog** y de motores de reglas como **Drools**,
aquí simulada con un engine simple.

## 2. ¿Cuándo utilizarlo?

- **Reglas de negocio** que cambian seguido y las define gente no-dev (pricing, elegibilidad).
- Motores de **decisión**: fraude, scoring, validaciones, beneficios.
- Cuando querés **separar** las políticas del código que las ejecuta.
- Problemas de **inferencia**/deducción sobre hechos.

## 3. ¿Cuándo NO utilizarlo?

- Algoritmos de **control fino** o hot-paths de rendimiento (imperativo gana).
- Lógica simple y estable donde un `if` alcanza y sobra.
- Cuando el **flujo explícito** es más claro que un conjunto de reglas.
- Equipos sin experiencia en motores de reglas (curva y debugging propios).

## 4. ¿Qué alternativas existen? (otros paradigmas)

- **Imperativo/procedural** — pasos que mutan estado (módulo `imperative-procedural`).
- **Orientado a objetos** — objetos con comportamiento (módulo `object-oriented`).
- **Funcional** — funciones puras y composición (módulo `functional`).

## 5. ¿Cómo funciona?

Cada `Rule` es `condición (Predicate) → conclusión (Consumer)` sobre la memoria de trabajo. El
`RulesEngine` hace **forward chaining**: dispara las reglas que se cumplen y aportan hechos nuevos, y
repite hasta el **punto fijo**.

```
hechos iniciales:  { vip, subtotal }
regla descuento-vip:  si vip           → discountRate = 0.10
regla descuento-base: si NO vip        → discountRate = 0.0
regla calcular-neto:  con rate+subtotal → discount, afterDiscount
regla envio-gratis:   si neto >= 1000  → shipping = 0, freeShipping = true
regla envio-pago:     si neto < 1000   → shipping = 50, freeShipping = false
regla calcular-total: neto + envío     → total
```

El orden de escritura **no** dicta el algoritmo: el motor deduce hasta que ninguna regla agrega nada.

## 6. Implementación paso a paso

1. Modelar `Rule` como `(name, description, when: Predicate, then: Consumer)`.
2. `RulesEngine.run(facts)`: itera las reglas y las dispara mientras aporten hechos nuevos (fixpoint).
3. Declarar la base de reglas del carrito en `CartRules.rules()`.
4. Registrar sólo hechos derivados **nuevos** (condiciones con `!has(...)`) para garantizar terminación.
5. Exponer `GET /evaluate` y `GET /rules` en el `CartController`.

## 7. Ejecución local

```bash
cd patterns-lab/08-paradigmas/logic-rules
docker compose up --build      # API en :8080

curl "localhost:8080/evaluate?vip=false&subtotal=1100"
# {"facts":{...,"discountRate":0.0,"freeShipping":true,"total":1100.0},
#  "firedRules":["descuento-base","calcular-neto","envio-gratis","calcular-total"]}

curl "localhost:8080/evaluate?vip=true&subtotal=1100"
# {"facts":{...,"discount":110.0,"afterDiscount":990.0,"shipping":50.0,"total":1040.0},
#  "firedRules":["descuento-vip","calcular-neto","envio-pago","calcular-total"]}

curl "localhost:8080/rules"
# [{"name":"descuento-vip","description":"Si el cliente es VIP entonces descuentoRate = 10%"}, ...]
```

## 8. Ventajas y desventajas

**Ventajas**
- Reglas de negocio **explícitas y editables** sin tocar el flujo.
- Separa **políticas** de la mecánica de ejecución.
- Agregar una regla no reescribe el algoritmo.

**Desventajas**
- Debugging propio (¿por qué disparó/no disparó una regla?).
- Riesgo de reglas contradictorias o bucles si no se cuida la terminación.
- Overhead y curva frente a un simple `if` para lógica trivial.

## 9. Trade-offs

Se **gana** flexibilidad y separación de políticas; se **resigna** control del flujo, previsibilidad
del rendimiento y facilidad de debugging. Regla práctica: motor de reglas cuando las políticas
cambian mucho y las define negocio; código imperativo/funcional cuando la lógica es estable.

## 10. Referencias

- Sterling & Shapiro — *The Art of Prolog*.
- Datalog (overview): https://en.wikipedia.org/wiki/Datalog
- Drools — *Business Rules Management*: https://www.drools.org/

---

## Estructura de esta carpeta

```text
logic-rules/
├── README.md · docker-compose.yml
├── backend/src/main/java/com/ar/laboratory/logicrules/
│   ├── LogicRulesApplication.java
│   ├── Rule.java · RulesEngine.java   # motor de inferencia (forward chaining)
│   ├── CartRules.java                  # base de reglas declarada como datos
│   └── CartController.java             # GET /evaluate, GET /rules
├── documentacion/  # LOGIC-RULES.pptx/pdf · ADR.md · Diagrama.mmd
└── extras/postman_collection.json
```


---

<!-- diagrama-mermaid -->
## 📊 Diagrama

```mermaid
%% Logico/por reglas: el motor encadena reglas sobre los hechos hasta el punto fijo
%% Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256
%% LinkedIn: https://www.linkedin.com/in/soriamaximilianorodrigo/
flowchart TD
    FACTS[Hechos - vip, subtotal] --> ENGINE[RulesEngine - forward chaining]
    ENGINE --> R1[descuento-vip / descuento-base]
    R1 --> R2[calcular-neto]
    R2 --> R3[envio-gratis / envio-pago]
    R3 --> R4[calcular-total]
    R4 --> FIX{Agrego hechos nuevos?}
    FIX -->|si| ENGINE
    FIX -->|no - punto fijo| OUT[total inferido]
    classDef c fill:#0F2A3F,stroke:#14B8A6,color:#fff;
    class FACTS,ENGINE,OUT c;
```


---

<!-- deck-preview -->
## 🎞️ Presentación

<p align="center">
  <a href="documentacion/LOGIC-RULES.pdf">
    <img width="70%" src="documentacion/imagenes/deck-preview.png" alt="Deck (primera slide)">
  </a>
</p>

> Deck completo (8 páginas) en [`LOGIC-RULES.pdf`](documentacion/LOGIC-RULES.pdf).
