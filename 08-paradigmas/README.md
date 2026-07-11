<!-- banner-badges -->
<p align="center">
  <a href="https://www.linkedin.com/in/soriamaximilianorodrigo/" target="_blank" rel="noopener noreferrer">
    <img width="100%" src="../docs/img/banner.gif" alt="Maximiliano Rodrigo Soria">
  </a>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Spring_Boot-3.3.5-06C69C?style=flat-square&logo=springboot&logoColor=white&labelColor=1A1C1F" alt="Spring Boot">
  <img src="https://img.shields.io/badge/Java-21-06C69C?style=flat-square&logo=openjdk&logoColor=white&labelColor=1A1C1F" alt="Java 21">
  <img src="https://img.shields.io/badge/Docker-Compose-06C69C?style=flat-square&logo=docker&logoColor=white&labelColor=1A1C1F" alt="Docker">
  <img src="https://img.shields.io/badge/Patterns_Lab-08%C2%B7Paradigmas-02ECB6?style=flat-square&labelColor=1A1C1F" alt="Categoría">
  <img src="https://img.shields.io/badge/Módulos-8-06C69C?style=flat-square&labelColor=1A1C1F" alt="Módulos">
</p>

# 08 · Paradigmas de Programación

Categoría del **Patterns-Lab**. Ocho mini-módulos, cada uno un **paradigma de programación** distinto, resolviendo el **mismo problema** —el total de un carrito con descuentos— para que el contraste de estilo se vea de un vistazo. Todos son backends Spring Boot 3.3.5 / Java 21 autocontenidos (`docker compose up`, puerto 8080), con README de 10 preguntas, ADR, diagrama Mermaid, colección Postman y deck de 8 páginas con casos prácticos.

**Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)

---

## Idea de la categoría

Un **paradigma** es una forma de pensar y estructurar el código. No hay uno "mejor": cada uno paga en distintos contextos, y los lenguajes modernos (Java, Kotlin, Scala, JS) son **multiparadigma a propósito**. Lo valioso es saber **cuándo** conviene cada uno. Estos módulos lo muestran con código ejecutable, no con teoría.

> La programación orientada a aspectos (AOP) es también un paradigma —complementario a la POO— pero vive en su propia categoría [`07-aop`](../07-aop/) porque atraviesa a las demás.

## Los 8 módulos

| Módulo | Paradigma | Familia | Idea central | Endpoints demo |
|---|---|---|---|---|
| [imperative-procedural](imperative-procedural/) | Imperativo / procedural | Imperativa | El *cómo* paso a paso: bucles y estado mutable | `GET /total`, `GET /trace` |
| [object-oriented](object-oriented/) | Orientado a objetos | Imperativa | Entidades con estado + comportamiento; polimorfismo | `GET /total`, `GET /discounts` |
| [functional](functional/) | Funcional | Declarativa | Funciones puras, inmutabilidad, `map`/`reduce`, composición | `GET /total`, `GET /pipeline` |
| [logic-rules](logic-rules/) | Lógico / reglas | Declarativa | Declarás hechos y reglas; el motor infiere | `GET /evaluate`, `GET /rules` |
| [reactive](reactive/) | Reactivo | Declarativa | Flujos asíncronos no bloqueantes con backpressure | `GET /numbers`, `GET /compute` |
| [event-driven](event-driven/) | Orientado a eventos | — | Productor publica; consumidores desacoplados reaccionan | `POST /orders`, `GET /events-log` |
| [concurrent](concurrent/) | Concurrente / paralelo | — | Tareas en paralelo; virtual threads (Java 21) | `GET /parallel`, `GET /race` |
| [metaprogramming](metaprogramming/) | Metaprogramación | — | El programa se inspecciona: reflection + anotaciones | `GET /introspect`, `GET /invoke` |

## El mismo problema, ocho estilos

El caso compartido es el **total de un carrito con descuentos** (subtotal 1100; VIP 10 %; envío gratis ≥ 1000). Al recorrer los módulos en orden se ve cómo cambia la **forma** de expresar la misma lógica:

- **Imperativo:** un bucle `for` acumula y una condición aplica el descuento inline.
- **OOP:** una jerarquía `Discount` con implementaciones; el total se arma por polimorfismo.
- **Funcional:** `stream().map().reduce()` y composición de funciones puras, sin mutar nada.
- **Lógico:** las reglas de descuento se **declaran** como datos y un motor las evalúa hasta punto fijo.
- **Reactivo / eventos / concurrente / metaprogramación:** desplazan el foco del *cálculo* al *flujo*, al *desacople*, al *paralelismo* y a la *introspección*, respectivamente.

## Cómo elegir un paradigma

| Señal en el problema | Paradigma |
|---|---|
| Secuencia de pasos, control fino de estado | Imperativo / procedural |
| Dominio rico con tipos que se comportan distinto | Orientado a objetos |
| Transformar/fi