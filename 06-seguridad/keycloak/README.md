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

# Keycloak — Identity Provider externo, Spring como Resource Server

> Módulo del *Software Architecture Lab*. Demuestra **un único concepto**: delegar la
> identidad de los usuarios a un **Identity Provider (IdP)** externo, **Keycloak**, y configurar
> Spring como **Resource Server** OAuth2/OIDC, que valida los JWT emitidos por el IdP sin manejar
> contraseñas, sesiones ni su propio login.

**Categoría:** seguridad
**Stack:** Spring Boot 3 · Java 21 · Spring Security OAuth2 Resource Server · Keycloak 25 · Docker Compose
**Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)

---

## Conceptos clave

| Término | Significado |
|---|---|
| **IdP (Identity Provider)** | Servicio externo que autentica usuarios y emite tokens (aquí, Keycloak). |
| **Resource Server** | El backend que consume el token: no autentica, solo lo valida y autoriza. |
| **issuer-uri** | URL del realm de Keycloak; de ahí Spring obtiene metadata y el JWKS. |
| **JWKS** | JSON Web Key Set: claves públicas del realm para verificar la firma del JWT. |
| **realm_access.roles** | Claim de Keycloak con los roles de realm del usuario. |

---

## 1. ¿Qué problema resuelve?

Cada backend que implementa su propio login termina reinventando hashing de contraseñas,
recuperación de cuenta, MFA, expiración de sesión y almacenamiento seguro de credenciales — con
todo el riesgo de seguridad que eso implica. Cuando además hay **varias aplicaciones** que deben
compartir la misma identidad de usuario (SSO), mantener esa lógica duplicada en cada servicio es
insostenible. Keycloak resuelve esto centralizando la identidad: es el único lugar que conoce
contraseñas y roles, y expone esa identidad como **tokens JWT firmados** que cualquier backend
puede validar sin llamarlo de vuelta en cada request.

## 2. ¿Cuándo utilizarlo?

- Cuando se necesita **SSO** entre múltiples aplicaciones/servicios.
- Cuando se quiere **delegar** login, MFA, recuperación de contraseña y gestión de usuarios a una
  pieza especializada en vez de construirla.
- Cuando hay que **federar identidad** con un directorio existente (LDAP/Active Directory) o con
  proveedores sociales (Google, GitHub).
- Cuando distintos clientes (web, mobile, service-to-service) necesitan **el mismo modelo de
  roles y permisos** administrado desde un solo lugar.

## 3. ¿Cuándo NO utilizarlo?

- Prototipos o servicios internos muy simples, de un solo cliente, donde levantar y operar
  Keycloak es más costo que beneficio.
- Cuando ya se paga por un IdP administrado (Auth0/Okta/Cognito) y no hay requisito de
  self-hosting.
- Comunicación **service-to-service** pura, donde un esquema de API Keys o mTLS puede ser más
  simple (ver el módulo `api-keys`).

## 4. ¿Qué alternativas existen?

- **Auth0 / Okta / AWS Cognito** — IdPs administrados equivalentes en el modelo (OIDC/OAuth2),
  sin infraestructura propia que operar, pero con costo por usuario activo y menor control.
- **JWT propio emitido por el backend** — sin dependencias externas, pero hay que construir y
  mantener a mano todo lo que un IdP ya resuelve (login, refresh, revocación, MFA).
- **API Keys** (módulo `api-keys`) — adecuado para clientes máquina-a-máquina, no para usuarios
  finales con sesiones y roles.

## 5. ¿Cómo funciona internamente?

Keycloak implementa **OIDC** (una capa de identidad sobre OAuth2). El flujo:

1. El usuario se autentica contra Keycloak (login, o `grant_type=password` en esta demo).
2. Keycloak emite un **JWT firmado** con la clave privada del realm; el token incluye claims
   estándar (`sub`, `iss`, `exp`) y propios de Keycloak (`preferred_username`,
   `realm_access.roles`).
3. El cliente llama al backend con `Authorization: Bearer <token>`.
4. Spring, configurado como Resource Server con `issuer-uri`, descarga (y cachea) el **JWKS** del
   realm — el conjunto de claves públicas — y con eso **valida la firma** del JWT sin necesidad de
   preguntarle a Keycloak en cada request. También valida `issuer` y expiración.
5. Un `JwtAuthenticationConverter` propio traduce `realm_access.roles` en authorities
   `ROLE_*`, habilitando `hasRole("USER")` / `@PreAuthorize` como si fueran roles locales.

Diagrama completo en [`documentacion/Diagrama.mmd`](./documentacion/Diagrama.mmd).

## 6. Implementación paso a paso

**En Keycloak (consola de administración, `http://localhost:8081`, admin/admin):**

1. Crear un **realm** nuevo llamado `patterns-lab` (menú superior izquierdo → *Create realm*).
2. Dentro del realm, ir a **Clients → Create client**: `client id = demo`, tipo *public*
   (sin client secret), y habilitar **Direct Access Grants** (necesario para pedir el token con
   `grant_type=password` desde `curl`, sin flujo de navegador).
3. Ir a **Realm roles → Create role**: crear el rol `USER`.
4. Ir a **Users → Create user**: crear un usuario, ponerle una contraseña en la pestaña
   *Credentials* (desmarcar *Temporary*), y asignarle el rol `USER` en *Role mapping*.

**En el backend:**

5. `spring-boot-starter-oauth2-resource-server` + `spring.security.oauth2.resourceserver.jwt.issuer-uri`
   apuntando al realm — con eso Spring ya sabe validar JWT.
6. `SecurityConfig` define qué rutas son públicas (`/api/public`) y cuáles requieren token
   (`/api/private`), y conecta el `JwtAuthenticationConverter`.
7. `KeycloakRealmRoleConverter` lee `realm_access.roles` del JWT y produce authorities `ROLE_*`.
8. `ApiController.privado(...)` usa `@PreAuthorize("hasRole('USER')")` y lee claims del
   `Jwt` inyectado con `@AuthenticationPrincipal`.

## 7. Ejecución local con Docker Compose

```bash
cd patterns-lab/06-seguridad/keycloak
docker compose up --build      # Keycloak en :8081, backend en :8080

# 1) Crear el realm/cliente/usuario/rol como se describe en la seccion 6 (consola en :8081).

# 2) Pedir un token al realm:
curl -X POST http://localhost:8081/realms/patterns-lab/protocol/openid-connect/token \
  -d 'client_id=demo' -d 'username=<usuario>' -d 'password=<password>' -d 'grant_type=password'

# 3) Probar los endpoints:
curl localhost:8080/api/public
curl localhost:8080/api/private -H "Authorization: Bearer <access_token>"
```

> Nota de red: dentro de Docker Compose el backend valida el `issuer-uri` contra
> `http://keycloak:8080/realms/patterns-lab` (nombre del servicio en la red interna), mientras
> que vos accedés a la consola y pedís el token vía `http://localhost:8081`. Ambas URLs apuntan
> al mismo Keycloak; solo cambia cómo se lo nombra desde adentro o desde afuera de la red Docker.

## 8. Ventajas y desventajas

**Ventajas**
- El backend no maneja contraseñas ni sesiones: menor superficie de ataque.
- SSO real entre múltiples aplicaciones que confíen en el mismo realm.
- MFA, federación (LDAP/AD/redes sociales), recuperación de cuenta y consola de admin ya vienen
  resueltos por Keycloak.
- Validación de JWT en el backend es *configuración* (`issuer-uri`), no código de autenticación.

**Desventajas**
- Nueva pieza de infraestructura para desplegar, actualizar y hacer HA (Keycloak + su base de
  datos).
- El login depende de la disponibilidad del IdP.
- Curva de aprendizaje para configurar realms, clients y roles correctamente.

## 9. Trade-offs

Se **gana** una identidad centralizada, SSO y un IdP con features maduras (MFA, federación,
auditoría) sin construirlas a mano. Se **resigna** simplicidad operativa: ahora hay un servicio
más para desplegar y monitorear, y el login pasa a depender de su disponibilidad. Para un único
servicio pequeño sin requisito de SSO, un JWT propio simple puede alcanzar; para un ecosistema de
varias aplicaciones, un IdP como Keycloak paga rápido su costo de operación.

## 10. Referencias

- Keycloak — *Getting started*: https://www.keycloak.org/getting-started/getting-started-docker
- Keycloak — Server Administration Guide: https://www.keycloak.org/docs/latest/server_admin/
- OpenID Connect — *Core spec*: https://openid.net/specs/openid-connect-core-1_0.html
- Spring Security — OAuth2 Resource Server: https://docs.spring.io/spring-security/reference/servlet/oauth2/resource-server/jwt.html

---

## Estructura de esta carpeta

```text
keycloak/
├── README.md · docker-compose.yml
├── backend/
│   └── src/main/java/com/ar/laboratory/keycloak/
│       ├── KeycloakApplication.java
│       ├── SecurityConfig.java              # SecurityFilterChain + JwtAuthenticationConverter
│       ├── KeycloakRealmRoleConverter.java  # realm_access.roles -> authorities ROLE_*
│       └── ApiController.java               # /api/public y /api/private (hasRole USER)
├── documentacion/  # KEYCLOAK.pptx · ADR.md · Diagrama.mmd
└── extras/postman_collection.json
```


---

<!-- diagrama-mermaid -->
## 📊 Diagrama

```mermaid
%% Keycloak como Identity Provider: login, JWT firmado, validacion en el Resource Server
%% Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256
%% LinkedIn: https://www.linkedin.com/in/soriamaximilianorodrigo/
flowchart LR
    U[Usuario] -->|1 login realm patterns-lab| KC[Keycloak IdP]
    KC -->|2 emite JWT firmado con clave del realm| U
    U -->|3 llama backend con Authorization Bearer JWT| RS[Spring Resource Server]
    RS -->|4 descarga JWKS del issuer-uri si no esta cacheado| KC
    RS -->|5 valida firma issuer expiracion y realm_access roles| RS
    RS -->|6a rol USER OK 200| U
    RS -->|6b sin rol o token invalido 403| U
    classDef c fill:#0F2A3F,stroke:#14B8A6,color:#fff;
    class KC,RS c;
```


---

<!-- deck-preview -->
## 🎞️ Presentación

<p align="center">
  <a href="documentacion/KEYCLOAK.pdf">
    <img width="70%" src="documentacion/imagenes/deck-preview.png" alt="Deck (primera slide)">
  </a>
</p>

> Deck completo (8 páginas) en [`KEYCLOAK.pdf`](documentacion/KEYCLOAK.pdf).
