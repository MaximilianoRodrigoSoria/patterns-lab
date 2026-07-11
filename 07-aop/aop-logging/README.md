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

# AOP — Programación Orientada a Aspectos (commonLogging)

> Módulo del *Software Architecture Lab*. Demuestra **un único concepto**: cómo AOP
> resuelve una *cross-cutting concern* (el logging de request, response y excepciones)
> sin acoplarla al código de negocio, mediante un aspecto reutilizable llamado
> **commonLogging**.

**Categoría:** aop (paradigma · cross-cutting concerns)
**Stack:** Spring Boot 3 · Spring AOP (AspectJ) · Java 21 · Docker Compose
**Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)

---

## ¿Qué es AOP en una frase?

La Programación Orientada a Aspectos (AOP) es un paradigma que permite **separar las
preocupaciones transversales** (logging, seguridad, transacciones, métricas, caché) de
la lógica de negocio, encapsulándolas en unidades llamadas **aspectos** que se aplican
de forma declarativa sobre puntos bien definidos del programa.

En este módulo el aspecto es el **commonLogging**: se escribe una sola vez y registra
automáticamente cada llamada a los métodos públicos de la aplicación.

### Vocabulario mínimo

| Término | Significado |
|---|---|
| **Aspecto** (`@Aspect`) | Módulo que encapsula una preocupación transversal. |
| **Join point** | Un punto de ejecución interceptable (aquí: la invocación de un método). |
| **Pointcut** (`@Pointcut`) | Expresión que selecciona *qué* join points interceptar. |
| **Advice** (`@Around`, `@Before`, `@AfterThrowing`) | *Qué* código ejecutar en esos puntos. |
| **Weaving** | Proceso de entrelazar el aspecto con el código objetivo (en Spring, vía proxy en runtime). |

---

## 1. ¿Qué problema resuelve?

En una aplicación real, el logging de entrada/salida/errores tiende a repetirse en cada
clase: `log.info("entrando a...")`, `log.info("saliendo con...")`, `try/catch` para
registrar la excepción. Esto genera **código duplicado**, ruido en la lógica de negocio
y trazas inconsistentes entre servicios.

AOP resuelve esto: la preocupación transversal (loguear) se define **una sola vez** en el
aspecto commonLogging y se aplica automáticamente a todos los métodos seleccionados por el
pointcut. La clase de negocio queda limpia y las trazas son homogéneas.

## 2. ¿Cuándo utilizarlo?

- Preocupaciones **transversales** que atraviesan muchas clases: logging, auditoría,
  métricas, seguridad, manejo de transacciones, caché, reintentos, cifrado.
- Cuando se busca **consistencia** (mismo formato de traza en todo el sistema).
- Cuando se quiere **poder activar/desactivar** el comportamiento por configuración, sin
  recompilar (aquí, `aop.logging.enabled`).

## 3. ¿Cuándo NO utilizarlo?

- Para lógica de **negocio central**: AOP oculta comportamiento y dificultaría su lectura.
- Cuando la interceptación agrega **latencia** en rutas críticas de alto rendimiento.
- Cuando el equipo no conoce AOP: el "código que se ejecuta sin verlo en el flujo" puede
  volverse difícil de depurar (efecto *"magia"*).
- En métodos `private`, `final` o llamadas internas del mismo bean: el proxy de Spring
  **no** los intercepta (ver sección 5).

## 4. ¿Qué alternativas existen?

- **Filtros / Interceptors HTTP** (`OncePerRequestFilter`, `HandlerInterceptor`): buenos
  para el borde web, pero no ven llamadas internas entre capas.
- **Decorator / Proxy manual**: explícito pero verboso y repetitivo.
- **Middleware** en frameworks funcionales o reactivos.
- **Bibliotecas de logging estructurado + MDC** para correlación (complementarias, no
  sustitutas: AOP decide *dónde y qué* loguear).
- **Micrometer / OpenTelemetry** para métricas y tracing (también apoyados en aspectos).

## 5. ¿Cómo funciona internamente?

Spring AOP usa **proxies dinámicos** en tiempo de ejecución. Cuando un bean coincide con
un pointcut, Spring lo envuelve en un proxy; las llamadas pasan primero por el aspecto y
luego por el método real.

El commonLogging usa un **advice `@Around`**, que puede ejecutar código antes y después
del método y capturar sus excepciones:

```
Cliente → [Proxy] → @Around(commonLogging)
                       ├── log REQUEST  (nombre de método + argumentos)
                       ├── joinPoint.proceed()  → método real
                       │        ├── ok    → log RESPONSE (valor retornado)
                       │        └── error → log EXCEPTION (clase, mensaje, stacktrace) y re-lanza
                       └── devuelve el resultado al cliente
```

Diagrama completo en [`documentacion/Diagrama.mmd`](./documentacion/Diagrama.mmd).

> **Limitación clave del proxy:** solo se interceptan llamadas **públicas** que entran
> *desde afuera* del bean. Una llamada de un método a otro método del **mismo** objeto
> (self-invocation) no pasa por el proxy y no se loguea.

## 6. Implementación paso a paso

1. **Dependencia:** `spring-boot-starter-aop` (trae AspectJ y habilita el auto-proxy).
2. **Propiedades:** [`AopLoggingProperties`](./backend/src/main/java/com/ar/laboratory/aoplogging/shared/logging/AopLoggingProperties.java)
   enlaza el prefijo `aop.logging.*` para configurar el comportamiento sin tocar código.
3. **Aspecto:** [`CommonLoggingAspect`](./backend/src/main/java/com/ar/laboratory/aoplogging/shared/logging/CommonLoggingAspect.java)
   define el `@Pointcut` sobre el paquete base y el `@Around` que emite REQUEST/RESPONSE/EXCEPTION.
   Se activa solo con `aop.logging.enabled=true` (`@ConditionalOnProperty`).
4. **Anotación opcional:** [`@CommonsLogging`](./backend/src/main/java/com/ar/laboratory/aoplogging/shared/logging/CommonsLogging.java)
   enriquece la traza con `tag`, `type` y `path` de negocio.
5. **Ejemplo:** el `GreetingController` y el `GreetingService` **no tienen ni una línea de
   logging**; el aspecto lo hace por ellos.

La guía para llevar este aspecto a **otro** proyecto está en
[`documentacion/COMMON-LOGGING-INTEGRACION.md`](./documentacion/COMMON-LOGGING-INTEGRACION.md).

## 7. Ejecución local con Docker Compose

```bash
cd patterns-lab/07-aop/aop-logging
docker compose up --build      # compila y levanta la API en :8080

# En otra terminal:
curl "http://localhost:8080/api/v1/greetings?name=Maxi"   # REQUEST + RESPONSE
curl "http://localhost:8080/api/v1/greetings/boom"         # REQUEST + EXCEPTION
```

En la consola del contenedor se ven los eventos en JSON, por ejemplo:

```json
{"timestamp":"...","level":"INFO","event":"REQUEST","class":"...GreetingController","method":"greet","tag":"GREETING","type":"GET","path":"/api/v1/greetings","arguments":{"name":"Maxi"}}
{"timestamp":"...","level":"INFO","event":"RESPONSE","class":"...GreetingController","method":"greet","response":"GreetingResponse[message=Hola, Maxi!...]"}
```

Sin Docker, con Gradle: `cd backend && ./gradlew bootRun` (requiere JDK 21).

## 8. Ventajas y desventajas

**Ventajas**
- Elimina código de logging duplicado; la lógica de negocio queda limpia.
- Trazas homogéneas y centralizadas (un solo lugar donde cambiar el formato).
- Activable/desactivable y parametrizable por configuración.
- No invasivo: se agrega o quita sin modificar los servicios.

**Desventajas**
- "Comportamiento invisible": lo que se ejecuta no está en el flujo lineal del código.
- Curva de aprendizaje (pointcuts, proxies, self-invocation).
- Overhead de la interceptación (mínimo aquí, pero existe).
- Riesgo de loguear datos sensibles si el pointcut es demasiado amplio.

## 9. Trade-offs

Se **gana** desacoplamiento, consistencia y mantenibilidad de las preocupaciones
transversales. Se **resigna** trazabilidad lineal del código (parte del comportamiento
ocurre "fuera de vista") y se asume una dependencia conceptual con el modelo de proxies de
Spring, más un pequeño costo de rendimiento. En logging/auditoría el intercambio casi
siempre conviene; en lógica de negocio, casi nunca.

## 10. Referencias

- Spring Framework — *Aspect Oriented Programming with Spring*: https://docs.spring.io/spring-framework/reference/core/aop.html
- Spring Boot — *Aspect-oriented Programming*: https://docs.spring.io/spring-boot/reference/using/aop.html
- AspectJ — *Programming Guide*: https://eclipse.dev/aspectj/doc/latest/progguide/index.html
- Baeldung — *Introduction to Spring AOP*: https://www.baeldung.com/spring-aop
- Implementación productiva de referencia: aspecto `Aspects` de `msb-universal-co`.

---

## Estructura de esta carpeta

```text
aop-logging/
├── README.md                     # este archivo (las 10 preguntas)
├── docker-compose.yml            # levanta la API demo
├── backend/                      # Spring Boot + Spring AOP (Java 21, Gradle)
│   ├── build.gradle
│   ├── Dockerfile
│   └── src/main/java/com/ar/laboratory/aoplogging/
│       ├── AopLoggingApplication.java
│       ├── example/              # controller + service SIN logging manual
│       └── shared/logging/       # el commonLogging reutilizable
│           ├── CommonLoggingAspect.java
│           ├── CommonsLogging.java
│           └── AopLoggingProperties.java
├── documentacion/
│   ├── AOP.pptx                  # presentación editable
│   ├── ADR.md                    # decisión de arquitectura
│   ├── Diagrama.mmd              # diagrama de secuencia (Mermaid)
│   └── COMMON-LOGGING-INTEGRACION.md   # cómo incorporar el commonLogging a otro proyecto
└── extras/
    └── postman_collection.json
```


---

<!-- diagrama-mermaid -->
## 📊 Diagrama

```mermaid
%% Diagrama de secuencia del commonLogging (advice @Around)
%% Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256
%% LinkedIn: https://www.linkedin.com/in/soriamaximilianorodrigo/
sequenceDiagram
    autonumber
    participant Cliente
    participant Proxy as Proxy Spring AOP
    participant Aspecto as CommonLoggingAspect
    participant Metodo as GreetingService (metodo real)
    participant Log as Logger (async)

    Cliente->>Proxy: greet("Maxi")
    Proxy->>Aspecto: aroundAdvice(joinPoint)
    Aspecto->>Log: evento REQUEST {method, arguments, tag}
    Aspecto->>Metodo: joinPoint.proceed()

    alt Ejecucion exitosa
        Metodo-->>Aspecto: GreetingResponse
        Aspecto->>Log: evento RESPONSE {response}
        Aspecto-->>Proxy: GreetingResponse
        Proxy-->>Cliente: 200 OK
    else Lanza excepcion
        Metodo-->>Aspecto: throw IllegalArgumentException
        Aspecto->>Log: evento EXCEPTION {class, message, stackTrace}
        Aspecto-->>Proxy: re-lanza la excepcion
        Proxy-->>Cliente: 4xx / 5xx
    end
```


---

<!-- deck-preview -->
## 🎞️ Presentación

<p align="center">
  <a href="documentacion/AOP.pdf">
    <img width="70%" src="documentacion/imagenes/deck-preview.png" alt="Deck (primera slide)">
  </a>
</p>

> Deck completo (8 páginas) en [`AOP.pdf`](documentacion/AOP.pdf).
