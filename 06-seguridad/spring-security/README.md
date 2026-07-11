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
  <img src="https://img.shields.io/badge/Patterns_Lab-06%C2%B7Seguridad-02ECB6?style=flat-square&labelColor=1A1C1F" alt="Categoría">
  <img src="https://img.shields.io/badge/Postman-Collection-06C69C?style=flat-square&logo=postman&logoColor=white&labelColor=1A1C1F" alt="Postman">
  <img src="https://img.shields.io/badge/Deck-8_páginas-06C69C?style=flat-square&logo=microsoftpowerpoint&logoColor=white&labelColor=1A1C1F" alt="Deck">
</p>

# Spring Security — filter chain, usuarios en memoria y roles

> Módulo del *Software Architecture Lab*. Demuestra **un único concepto**: el flujo básico de
> autenticación y autorización de Spring Security — un `SecurityFilterChain` declarativo,
> usuarios `InMemoryUserDetailsManager`, autenticación con **HTTP Basic** y autorización por
> **rol** sobre distintos endpoints.

**Categoría:** seguridad
**Stack:** Spring Boot 3 · Java 21 · Spring Security 6 · Docker Compose
**Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)

---

## Conceptos clave

| Término | Significado |
|---|---|
| **SecurityFilterChain** | Cadena de filtros servlet que intercepta cada request y decide autenticación/autorización. |
| **UserDetailsService** | Contrato para resolver un usuario (credenciales + authorities); acá lo implementa `InMemoryUserDetailsManager`. |
| **AuthenticationManager** | Orquesta la autenticación: delega en un `AuthenticationProvider` que usa el `UserDetailsService` y el `PasswordEncoder`. |
| **Authority / Role** | Permiso otorgado a un usuario (`ROLE_USER`, `ROLE_ADMIN`) que la filter chain compara contra lo requerido por cada ruta. |

---

## 1. ¿Qué problema resuelve?

Casi cualquier API necesita responder dos preguntas antes de ejecutar lógica de negocio:
**¿quién sos?** (autenticación) y **¿qué podés hacer?** (autorización). Escribir esto a mano —
parsear headers, validar credenciales, cortar el request si falta permiso — es repetitivo y
fácil de hacer mal. Spring Security resuelve esto con un **filter chain declarativo**: se
configura una vez qué rutas son públicas y qué rol exige cada una, y el framework se encarga de
interceptar, autenticar y autorizar antes de que el request llegue al controller.

## 2. ¿Cuándo utilizarlo?

- Cualquier aplicación Spring Boot que exponga endpoints y necesite proteger algunos de ellos.
- Cuando el modelo de permisos es por **rol** (RBAC) y alcanza con autenticación HTTP estándar.
- Prototipos, demos, backoffices internos o APIs simples donde HTTP Basic es suficiente.
- Como base sobre la que después se agregan JWT, OAuth2 o un `UserDetailsService` real contra
  base de datos (este módulo es el "hola mundo" del que parten esos otros módulos de la misma
  categoría).

## 3. ¿Cuándo NO utilizarlo?

- Cuando se necesita **SSO** o delegar la identidad a un proveedor externo (ver el módulo
  `oauth2` / `keycloak`).
- APIs públicas consumidas por SPAs o apps móviles, donde conviene un token portable como
  **JWT** en vez de reenviar usuario/contraseña en cada request (ver el módulo `jwt`).
- Sistemas con miles de usuarios y necesidad de rotación de credenciales: un
  `InMemoryUserDetailsManager` no persiste ni escala; hace falta un `UserDetailsService` contra
  base de datos.
- Cuando la autorización depende de reglas dinámicas o de negocio, no solo de un rol fijo (ahí
  conviene `@PreAuthorize` con SpEL o un motor de políticas).

## 4. ¿Qué alternativas existen?

- **Apache Shiro** — framework de seguridad alternativo, con filosofía similar pero menos
  integrado al ecosistema Spring.
- **Filtros propios** (`OncePerRequestFilter` a mano) sin el framework — más control, mucho más
  código y superficie de error.
- **Auth en el gateway/edge** — delegar todo el chequeo de autenticación/autorización a un API
  Gateway o service mesh (ver el módulo `api-gateway`), dejando los servicios internos sin
  seguridad propia (o con una capa liviana de defensa en profundidad).
- **JWT / OAuth2 / Keycloak** — para escenarios con tokens, SSO o identidad delegada (otros
  módulos de esta misma categoría).

## 5. ¿Cómo funciona internamente?

```
Request → SecurityFilterChain
            └─ BasicAuthenticationFilter extrae usuario:contraseña del header Authorization
                 └─ AuthenticationManager valida contra UserDetailsService (+ PasswordEncoder)
                      └─ SecurityContext guarda el Authentication ya autenticado
                           └─ AuthorizationFilter compara la authority requerida por la ruta
                                ├─ sin rol suficiente → 403 Forbidden
                                ├─ sin autenticar → 401 Unauthorized
                                └─ autorizado → llega al controller
```

Cada request HTTP atraviesa la `SecurityFilterChain` configurada en
[`SecurityConfig`](./backend/src/main/java/com/ar/laboratory/springsecurity/SecurityConfig.java).
El filtro de Basic Auth intenta extraer credenciales del header `Authorization: Basic ...`; si
existen, el `AuthenticationManager` las valida usando el `UserDetailsService`
(`InMemoryUserDetailsManager`) y el `PasswordEncoder` (BCrypt). Si la autenticación es válida, el
resultado se guarda en el `SecurityContext` (por request, ya que la app no usa sesión). Luego, un
filtro de autorización compara las authorities del usuario contra lo exigido por la ruta
(`hasRole("USER")`, `hasRole("ADMIN")` o `permitAll`). Diagrama completo en
[`documentacion/Diagrama.mmd`](./documentacion/Diagrama.mmd).

## 6. Implementación paso a paso

1. Agregar la dependencia `spring-boot-starter-security` (ya trae Basic Auth por defecto).
2. Declarar un `@Bean PasswordEncoder` (BCrypt) — nunca comparar contraseñas en texto plano.
3. Declarar un `@Bean InMemoryUserDetailsManager` con los usuarios de demo y sus roles.
4. Declarar un `@Bean SecurityFilterChain` que mapee rutas a reglas de autorización
   (`permitAll`, `hasRole(...)`, `authenticated()`) y habilite `httpBasic(...)`.
5. Exponer los endpoints en un `@RestController` normal: la protección ya quedó resuelta antes
   de que el request llegue al método.

## 7. Ejecución local con Docker Compose

```bash
cd patterns-lab/06-seguridad/spring-security
docker compose up --build      # API en :8080

curl localhost:8080/public                    # 200, sin autenticar
curl -u user:user localhost:8080/user         # 200, ROLE_USER
curl -u admin:admin localhost:8080/admin      # 200, ROLE_ADMIN
curl -u user:user localhost:8080/admin        # 403, autenticado pero sin el rol
curl localhost:8080/user                      # 401, sin credenciales
```

## 8. Ventajas y desventajas

**Ventajas**
- Configuración declarativa: la política de acceso queda centralizada y es fácil de leer.
- Integración nativa con el resto del ecosistema Spring (MVC, Actuator, OAuth2, etc.).
- Extensible: el mismo modelo (`UserDetailsService`, `AuthenticationProvider`,
  `SecurityFilterChain`) escala hacia JWT, OAuth2 o LDAP sin rehacer la arquitectura.

**Desventajas**
- Curva de aprendizaje: la cadena de filtros y sus abstracciones no son triviales al principio.
- HTTP Basic reenvía credenciales en cada request (bajo TLS es seguro, pero no es ideal para
  SPAs/móviles frente a un token).
- `InMemoryUserDetailsManager` no sirve para producción: no persiste usuarios ni soporta alta
  concurrencia de escritura.

## 9. Trade-offs

**In-memory vs. base de datos:** los usuarios en memoria son perfectos para demos y tests, pero
en producción el `UserDetailsService` debe resolver contra una tabla de usuarios real, con
contraseñas hasheadas y persistidas. **Basic vs. JWT:** Basic es simple y no requiere infraestructura
adicional, pero acopla cada request a la verificación de credenciales contra el store de
usuarios; JWT desacopla la verificación (una firma, sin ir a la base) a costa de manejar
expiración, revocación y refresh. Regla práctica: Basic para demos, scripts internos y APIs
simples; JWT/OAuth2 para clientes web/móviles y sistemas distribuidos.

## 10. Referencias

- Spring Security — *Reference*: https://docs.spring.io/spring-security/reference/index.html
- Spring Security — *Servlet Authentication Architecture*: https://docs.spring.io/spring-security/reference/servlet/authentication/architecture.html
- Spring Security — *Authorization*: https://docs.spring.io/spring-security/reference/servlet/authorization/index.html
- Spring Security Test: https://docs.spring.io/spring-security/reference/servlet/test/index.html

---

## Estructura de esta carpeta

```text
spring-security/
├── README.md · docker-compose.yml
├── backend/
│   └── src/main/java/com/ar/laboratory/springsecurity/
│       ├── SpringSecurityApplication.java
│       ├── SecurityConfig.java     # SecurityFilterChain + InMemoryUserDetailsManager
│       └── DemoController.java     # /public · /user · /admin
├── documentacion/  # SPRING-SECURITY.pptx (en outputs) · ADR.md · Diagrama.mmd
└── extras/postman_collection.json
```


---

<!-- diagrama-mermaid -->
## 📊 Diagrama

```mermaid
%% Spring Security: filter chain, Basic Auth y autorización por rol
%% Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256
%% LinkedIn: https://www.linkedin.com/in/soriamaximilianorodrigo/
flowchart TD
    REQ[Request HTTP] --> CHAIN[SecurityFilterChain]
    CHAIN --> BASIC[BasicAuthenticationFilter - extrae usuario y contraseña del header Authorization]
    BASIC --> AM[AuthenticationManager]
    AM --> UDS[UserDetailsService - InMemoryUserDetailsManager]
    UDS --> PE[PasswordEncoder - BCrypt valida la contraseña]
    PE -->|credenciales invalidas| U401[401 Unauthorized]
    PE -->|credenciales validas| CTX[SecurityContext guarda el Authentication]
    CTX --> AUTHZ[AuthorizationFilter - compara rol requerido por la ruta]
    AUTHZ -->|permitAll: /public| CTRL[DemoController]
    AUTHZ -->|rol insuficiente| F403[403 Forbidden]
    AUTHZ -->|rol correcto: ROLE_USER o ROLE_ADMIN| CTRL
    classDef c fill:#0F2A3F,stroke:#14B8A6,color:#fff;
    class CHAIN,AM,UDS,CTX,AUTHZ c;
```


---

<!-- deck-preview -->
## 🎞️ Presentación

<p align="center">
  <a href="documentacion/SPRING-SECURITY.pdf">
    <img width="70%" src="documentacion/imagenes/deck-preview.png" alt="Deck (primera slide)">
  </a>
</p>

> Deck completo (8 páginas) en [`SPRING-SECURITY.pdf`](documentacion/SPRING-SECURITY.pdf).
