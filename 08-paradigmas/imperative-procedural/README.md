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

# Imperativo / Procedural — describir el CÓMO, mutando estado paso a paso

> Módulo del *Software Architecture Lab* · Categoría **08 · Paradigmas de Programación**.
> Demuestra **un paradigma**: el estilo **imperativo/procedural**, donde el programa es una
> secuencia de instrucciones que **mutan estado** con bucles y variables temporales. Resuelve el
> mismo problema que los otros paradigmas (total de un carrito con descuentos) para notar el
> contraste de estilo.

**Categoría:** paradigmas
**Stack:** Spring Boot 3.3.5 · Java 21 · Gradle · Docker Compose
**Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)

---

## 1. ¿Qué problema resuelve?

Necesitamos calcular el total de un carrito (subtotal, descuento VIP, envío por umbral). El estilo
**imperativo** lo resuelve como una **receta de pasos**: recorrer los ítems con un bucle `for`,
acumular en una variable, aplicar `if` sobre el resultado y mutar el total. Es la forma más directa
y cercana a cómo funciona la máquina: describe el **CÓMO** hacer el cálculo, instrucción por
instrucción.

## 2. ¿Cuándo utilizarlo?

- Algoritmos **paso a paso** donde el orden y la mutación son la esencia (parsers, loops de juego).
- Código **hot-path** donde importa el control fino de memoria y CPU.
- Scripts y utilidades **cortas y directas**, sin necesidad de abstracción.
- Cuando el equipo razona mejor con un flujo lineal y explícito.

## 3. ¿Cuándo NO utilizarlo?

- Lógica de negocio grande donde la **mutación de estado** dispersa vuelve el código frágil.
- Cuando se busca **testeo fácil** y razonamiento local (la funcional gana ahí).
- Dominios ricos que piden **modelado con objetos** y polimorfismo.
- Reglas que cambian mucho: un enfoque **declarativo/por reglas** es más mantenible.

## 4. ¿Qué alternativas existen? (otros paradigmas)

- **Orientado a objetos** — objetos con comportamiento y polimorfismo (módulo `object-oriented`).
- **Funcional** — funciones puras, inmutabilidad y composición (módulo `functional`).
- **Lógico / por reglas** — declarás hechos y reglas y el motor infiere (módulo `logic-rules`).

## 5. ¿Cómo funciona?

`CartProcedures` es una clase de **métodos estáticos** (procedimientos). El carrito se modela con
**arreglos paralelos** (`NAMES`, `PRICES`, `QTYS`). El cálculo muta estado:

```
subtotal:      acc = 0;  for i:  acc += PRICES[i] * QTYS[i]
descuento:     if (vip) discount = subtotal * 0.10
neto:          afterDiscount = subtotal - discount
envío:         shipping = 50;  if (afterDiscount >= 1000) shipping = 0
total:         total = afterDiscount + shipping
```

El endpoint `GET /trace` devuelve la traza de esa mutación para verla explícita.

## 6. Implementación paso a paso

1. Modelar el carrito con arreglos paralelos (estilo procedural clásico).
2. `subtotal()`: bucle `for` con índice + acumulador que se muta.
3. `total(vip)`: variables temporales `discount`, `afterDiscount`, `shipping`, `total` con `if`.
4. Redondear y devolver un `Breakdown` con los valores intermedios.
5. Exponer `GET /total` y `GET /trace` en el `CartController`.

## 7. Ejecución local

```bash
cd patterns-lab/08-paradigmas/imperative-procedural
docker compose up --build      # API en :8080

curl "localhost:8080/total?vip=false"
# {"subtotal":1100.0,"discount":0.0,"afterDiscount":1100.0,"shipping":0.0,"total":1100.0}

curl "localhost:8080/total?vip=true"
# {"subtotal":1100.0,"discount":110.0,"afterDiscount":990.0,"shipping":50.0,"total":1040.0}

curl "localhost:8080/trace?vip=true"
# ["acc += Notebook stand (600.0 x 1) = 600.0", ... , "total = 1040.0"]
```

> Nota didáctica: siendo VIP el descuento baja el neto por debajo de 1000, así que **aparece** el
> costo de envío. Es la interacción de dos reglas resuelta imperativamente.

## 8. Ventajas y desventajas

**Ventajas**
- Directo e intuitivo; mapea 1:1 con la ejecución de la máquina.
- Control fino de memoria y rendimiento.
- Curva de aprendizaje baja; poca ceremonia.

**Desventajas**
- La **mutación de estado** dispersa dificulta el razonamiento y el testeo.
- Escala mal en lógica de negocio compleja.
- Propenso a bugs por orden de pasos y estado compartido.

## 9. Trade-offs

Se **gana** simplicidad y control; se **resigna** composabilidad, testeo local y expresividad. Regla
práctica: imperativo para algoritmos cortos y hot-paths; para dominios ricos, conviene POO,
funcional o reglas.

## 10. Referencias

- *Structured Programming* — Dijkstra, Dahl, Hoare.
- Java Language Specification — Blocks and Statements: https://docs.oracle.com/javase/specs/
- *Imperative vs declarative programming* (MDN glossary): https://developer.mozilla.org/en-US/docs/Glossary/Imperative_programming

---

## Estructura de esta carpeta

```text
imperative-procedural/
├── README.md · docker-compose.yml
├── backend/src/main/java/com/ar/laboratory/imperativeprocedural/
│   ├── ImperativeProceduralApplication.java
│   ├── CartProcedures.java     # procedimientos: for + variables temporales
│   └── CartController.java      # GET /total, GET /trace
├── documentacion/  # IMPERATIVE-PROCEDURAL.pptx/pdf · ADR.md · Diagrama.mmd
└── extras/postman_collection.json
```


---

<!-- diagrama-mermaid -->
## 📊 Diagrama

```mermaid
%% Imperativo/procedural: total del carrito calculado paso a paso, mutando estado
%% Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256
%% LinkedIn: https://www.linkedin.com/in/soriamaximilianorodrigo/
flowchart TD
    START[Inicio - acc = 0] --> LOOP{Quedan items?}
    LOOP -->|si| ACC[acc += precio x cantidad] --> LOOP
    LOOP -->|no| SUB[subtotal = acc]
    SUB --> VIP{vip?}
    VIP -->|si| DESC[discount = subtotal x 0.10]
    VIP -->|no| NODESC[discount = 0]
    DESC --> NETO[afterDiscount = subtotal - discount]
    NODESC --> NETO
    NETO --> ENV{afterDiscount >= 1000?}
    ENV -->|si| FREE[shipping = 0]
    ENV -->|no| PAGO[shipping = 50]
    FREE --> TOTAL[total = afterDiscount + shipping]
    PAGO --> TOTAL
    classDef c fill:#0F2A3F,stroke:#14B8A6,color:#fff;
    class START,SUB,NETO,TOTAL c;
```


---

<!-- deck-preview -->
## 🎞️ Presentación

<p align="center">
  <a href="documentacion/IMPERATIVE-PROCEDURAL.pdf">
    <img width="70%" src="documentacion/imagenes/deck-preview.png" alt="Deck (primera slide)">
  </a>
</p>

> Deck completo (8 páginas) en [`IMPERATIVE-PROCEDURAL.pdf`](documentacion/IMPERATIVE-PROCEDURAL.pdf).
