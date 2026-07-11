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

# AOP · Seguridad declarativa — control de acceso con `@RequiresRole`

> Módulo del *Software Architecture Lab*. Demuestra **un único concepto**: aplicar
> **autorización transversal** con AOP. Una anotación propia `@RequiresRole("ADMIN")` marca
> los métodos protegidos y un `@Aspect` con advice `@Before` verifica el rol actual antes de
> ejecutarlos, cortando con **403** si no alcanza. El negocio queda sin un solo `if` de seguridad.

**Categoría:** 07 · AOP (Programación Orientada a Aspectos)
**Stack:** Spring Boot 3.3.5 · Java 21 · `spring-boot-starter-aop` (AspectJ) · Docker Compose
**Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)

---

## Conceptos clave

| Término | Significado |
|---|---|
| **Cross-cutting concern** | Preocupación transversal (aquí, la autorización) presente en muchos métodos. |
| **`@RequiresRole`** | Anotación de negocio, sin lógica; declara el rol exigido. |
| **Join point** | Un punto ejecutable interceptable (la invocación del método anotado). |
| **Advice `@Before`** | Código que corre *antes* del método; ideal para validar y abortar. |
| **Pointcut `@annotation(...)`** | Selecciona los join points marcados por la anotación. |

---

## 1. ¿Qué problema resuelve?

La autorización (¿este usuario puede ejecutar esta operación?) tiende a repetirse como un `if`
al inicio de decenas de métodos: `if (!currentRole.equals("ADMIN")) throw ...`. Ese código está
esparcido, se olvida, se copia mal y ensucia la lógica de negocio. AOP permite escribir la regla
**una sola vez** en un aspecto y aplicarla de forma **declarativa** con una anotación
`@RequiresRole("ADMIN")`, dejando el negocio limpio y la política de acceso centralizada.

## 2. ¿Cuándo utilizarlo?

- Cuando la autorización por rol/permiso se repite en muchos métodos.
- Cuando querés una política **declarativa y auditable** (leés la anotación y sabés qué se exige).
- Para complementar la seguridad de borde (gateway) con chequeos **a nivel de método**.
- En equipos donde conviene separar "qué hace el método" de "quién puede ejecutarlo".

## 3. ¿Cuándo NO utilizarlo?

- Reglas de autorización **muy dinámicas** que dependen del *contenido* del recurso
  (ej. "el dueño del pedido") — ahí conviene lógica explícita o Spring Security con `@PreAuthorize`
  y SpEL sobre argumentos.
- Cuando ya usás un framework de seguridad completo: mejor apoyarse en él que reinventar.
- Métodos internos llamados dentro de la misma clase (el proxy AOP no intercepta *self-invocation*).

## 4. ¿Qué alternativas existen?

- **Spring Security** con `@PreAuthorize`/`@Secured` (producción, mucho más completo).
- **Filtros/Interceptores** HTTP (autorización a nivel de request, no de método).
- **Gateway/API Gateway** para autorización en el borde.
- **Chequeos imperativos** explícitos (lo que este patrón busca evitar).

## 5. ¿Cómo funciona internamente?

```
Request ──(header X-Role: ADMIN)──► RoleContextFilter ──► CurrentRole (ThreadLocal)
Controller.updateSettings()  ──► Proxy Spring AOP
        │
        ├─ @Before RequiresRoleAspect.checkRole(): compara CurrentRole vs @RequiresRole
        │        rol OK  ─────────────► ejecuta el método real ──► 200
        │        rol NO  ─► throw AccessDeniedException ──────────► 403 (el método NUNCA corre)
```

El [`RoleContextFilter`](./backend/src/main/java/com/ar/laboratory/aopsecurity/shared/RoleContextFilter.java)
lee el header `X-Role` (simula extraerlo de un JWT) y lo guarda en un `ThreadLocal`
([`CurrentRole`](./backend/src/main/java/com/ar/laboratory/aopsecurity/shared/CurrentRole.java)).
El [`RequiresRoleAspect`](./backend/src/main/java/com/ar/laboratory/aopsecurity/shared/RequiresRoleAspect.java)
intercepta con `@Before` cualquier método anotado y aborta con 403 si el rol no coincide.
Diagrama en [`documentacion/Diagrama.mmd`](./documentacion/Diagrama.mmd).

## 6. Implementación paso a paso

1. Agregar `spring-boot-starter-aop` (habilita `@EnableAspectJAutoProxy` por defecto).
2. Crear la anotación `@RequiresRole(String value)` con `@Retention(RUNTIME)`.
3. Publicar el rol del request en un `ThreadLocal` mediante un `OncePerRequestFilter`.
4. Escribir el `@Aspect` con `@Before("@annotation(requiresRole)")` que compara los roles.
5. Lanzar una excepción `@ResponseStatus(FORBIDDEN)` cuando no coincide.
6. Anotar los métodos sensibles con `@RequiresRole("ADMIN")`.

## 7. Ejecución local con Docker Compose

```bash
cd patterns-lab/07-aop/aop-security
docker compose up --build      # API en :8080

# Endpoint público (sin anotación): responde a cualquiera
curl -i localhost:8080/api/v1/reports

# Endpoint protegido con @RequiresRole("ADMIN")
curl -i -H "X-Role: ADMIN" -X POST "localhost:8080/api/v1/admin/settings?key=theme&value=dark"  # 200
curl -i -H "X-Role: USER"  -X POST  localhost:8080/api/v1/admin/settings                        # 403
curl -i                    -X POST  localhost:8080/api/v1/admin/settings                        # 403 (sin rol)

curl "localhost:8080/api/v1/whoami"   # muestra el rol resuelto para el request
```

## 8. Ventajas y desventajas

**Ventajas**
- Política de acceso **centralizada** y aplicada de forma declarativa.
- El negocio queda **sin código de seguridad** entremezclado.
- Fácil de auditar: la anotación documenta el requisito en el propio método.
- Consistente: la misma regla se aplica idéntica en todos los puntos.

**Desventajas**
- Solo intercepta llamadas a través del **proxy** (no *self-invocation*).
- Menos flexible que SpEL/`@PreAuthorize` para reglas basadas en datos.
- Requiere disciplina: si olvidás la anotación, el método queda abierto.

## 9. Trade-offs

Se **gana** limpieza, consistencia y una política auditable; se **resigna** flexibilidad frente a
reglas que dependen del contenido y se asume la limitación del proxy. Regla práctica: para
autorización **por rol/permiso** declarativa, AOP (o Spring Security method-level); para reglas
sobre **el dato concreto**, lógica explícita o SpEL.

## 10. Referencias

- Spring AOP — *Aspect Oriented Programming with Spring*: https://docs.spring.io/spring-framework/reference/core/aop.html
- Spring Security — *Method Security*: https://docs.spring.io/spring-security/reference/servlet/authorization/method-security.html
- AspectJ — *Programming Guide*: https://eclipse.dev/aspectj/doc/latest/progguide/index.html

---

## Estructura de esta carpeta

```text
aop-security/
├── README.md · docker-compose.yml
├── backend/
│   └── src/main/java/com/ar/laboratory/aopsecurity/
│       ├── AopSecurityApplication.java
│       ├── shared/   # RequiresRole · RequiresRoleAspect · CurrentRole · RoleContextFilter · AccessDeniedException · SecurityProperties
│       └── example/  # AdminController · AdminService · SettingsResponse
├── documentacion/  # AOP-SECURITY.pptx · ADR.md · Diagrama.mmd
└── extras/postman_collection.json
```


---

<!-- diagrama-mermaid -->
## 📊 Diagrama

```mermaid
%% Flujo del aspecto de seguridad (@RequiresRole, advice @Before)
%% Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256
%% LinkedIn: https://www.linkedin.com/in/soriamaximilianorodrigo/
flowchart TD
    A["Cliente<br/>header X-Role: ADMIN | USER"] --> B["RoleContextFilter<br/>publica el rol en CurrentRole (ThreadLocal)"]
    B --> C["Proxy Spring AOP<br/>del controller/service"]
    C --> D{"Join point:<br/>metodo con @RequiresRole?"}
    D -- No --> M["Ejecuta el metodo real<br/>(endpoint publico)"]
    D -- Si --> E["@Before RequiresRoleAspect.checkRole()"]
    E --> F{"CurrentRole == rol exigido?"}
    F -- Si --> M
    F -- No --> G["throw AccessDeniedException<br/>HTTP 403 - el metodo NO se ejecuta"]
    M --> H["200 OK"]

    classDef c fill:#0F2A3F,stroke:#14B8A6,color:#fff;
    class A,B,C,D,E,F,G,H,M c;
```


---

<!-- deck-preview -->
## 🎞️ Presentación

<p align="center">
  <a href="documentacion/AOP-SECURITY.pdf">
    <img width="70%" src="documentacion/imagenes/deck-preview.png" alt="Deck (primera slide)">
  </a>
</p>

> Deck completo (8 páginas) en [`AOP-SECURITY.pdf`](documentacion/AOP-SECURITY.pdf).
