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

# OAuth2 — delegar autenticación con tokens, sin compartir contraseñas

> Módulo del *Software Architecture Lab*. Demuestra **un único concepto**: el flujo
> `client_credentials` de OAuth2 — un cliente se autentica una vez ante un **authorization
> server** y recibe un **access_token** (JWT) que después presenta ante un **resource server**,
> sin repetir sus credenciales en cada llamada.

**Categoría:** seguridad
**Stack:** Spring Boot 3 · Java 21 · Docker Compose (JWT HS256 firmado a mano, sin librerías de JWT)
**Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)

> **Relación con [`jwt`](../jwt) y [`keycloak`](../keycloak):** OAuth2 es el **protocolo** de
> delegación de autorización; JWT es un **formato** de token muy usado para materializar el
> `access_token`; Keycloak es un **authorization server real** que implementa OAuth2 en
> producción. Esta demo implementa un mini authorization server propio, a mano, solo para
> enseñar el mecanismo.

---

## Conceptos clave

| Término | Significado |
|---|---|
| **Authorization server** | Quien autentica al cliente y emite el `access_token` (`/oauth/token`). |
| **Resource server** | Quien expone el recurso protegido y valida el token (`/api/resource`). |
| **client_credentials** | Grant type para comunicación machine-to-machine (sin usuario humano). |
| **authorization_code** | Grant type para apps con usuario humano y navegador (con redirect). |
| **Bearer token** | El token se presenta en el header `Authorization: Bearer <token>`. |

---

## 1. ¿Qué problema resuelve?

Sin OAuth2, cada cliente que necesita llamar a una API tendría que enviar sus credenciales
(usuario/contraseña o `client_id`/`client_secret`) en **cada request**, o esas credenciales
quedarían embebidas en cada integración. OAuth2 separa **autenticarse** (una vez, contra el
authorization server) de **usar el recurso** (con un token de corta vida, en cada llamada). El
token se puede revocar, tiene expiración, y nunca expone la contraseña/secreto original al
resource server.

## 2. ¿Cuándo utilizarlo?

- Comunicación **machine-to-machine**: un servicio llama a otro sin usuario de por medio
  (`client_credentials`) — ej. un job batch, una integración B2B, un microservicio interno.
- Apps con **usuario humano** que necesitan acceder a una API en su nombre, con consentimiento
  explícito (`authorization_code`) — ej. "iniciar sesión con Google", una app que pide acceso al
  Drive del usuario.
- APIs públicas que necesitan un modelo de autorización estándar, interoperable entre clientes.

## 3. ¿Cuándo NO utilizarlo?

- Sistemas internos muy simples, de bajo riesgo, donde una API key estática alcanza (ver el
  módulo [`api-keys`](../api-keys)) y el overhead de un authorization server no se justifica.
- Cuando ya existe un mecanismo de sesión/cookie tradicional que cubre el caso de uso (apps
  monolíticas server-rendered sin API pública).
- Prototipos internos de altísima confianza donde agregar un authorization server retrasa la
  entrega sin beneficio de seguridad real.

## 4. ¿Qué alternativas existen?

- **API keys estáticas** — más simple, sin expiración ni delegación fina (ver [`api-keys`](../api-keys)).
- **mTLS (mutual TLS)** — autenticación a nivel de transporte, sin token aplicativo.
- **SAML** — protocolo más antiguo de SSO, orientado a XML, común en entornos corporativos.
- **Sesiones + cookies** — para apps tradicionales server-rendered, sin necesidad de un token
  portable entre servicios.

## 5. ¿Cómo funciona internamente?

```
Cliente                          TokenController (/oauth/token)         ResourceController (/api/resource)
   │  POST client_id+secret+grant_type ──▶  ClientStore.isValid()
   │                                        │
   │                                        ├─ inválidas → 401 invalid_client
   │                                        └─ válidas   → JwtService.issue(sub=client_id, ttl=3600)
   │  ◀── access_token (JWT), token_type=Bearer, expires_in=3600
   │
   │  GET Authorization: Bearer <jwt> ──────────────────────────────────▶  JwtService.verify(jwt)
   │                                                                       ├─ firma/exp inválida → 401 invalid_token
   │  ◀────────────────────────────────────────────── 200 {resource, client=sub} ┘
```

El [`JwtService`](./backend/src/main/java/com/ar/laboratory/oauth2/JwtService.java) firma y
verifica el JWT **a mano** con `javax.crypto.Mac` (`HmacSHA256`) y Base64URL sin padding — sin
ninguna librería de JWT — para que el mecanismo de header/payload/firma quede completamente a la
vista. Diagrama completo en [`documentacion/Diagrama.mmd`](./documentacion/Diagrama.mmd).

### `authorization_code` vs `client_credentials`

| | `client_credentials` (esta demo) | `authorization_code` (no implementado acá) |
|---|---|---|
| **Quién se autentica** | El propio cliente (una app/servicio) | Un usuario humano, vía navegador |
| **Consentimiento** | No aplica (no hay usuario) | El usuario aprueba explícitamente el acceso |
| **Flujo** | Un solo `POST /oauth/token` directo | Redirect a login → `code` → intercambio por token |
| **Caso típico** | Microservicios, jobs, integraciones B2B | "Iniciar sesión con Google/GitHub", apps que acceden a datos del usuario |
| **Credenciales** | `client_id` + `client_secret` | Login del usuario + `client_id` (sin `client_secret` en público) |

`authorization_code` agrega un paso de **redirect** (el cliente manda al usuario al authorization
server, que lo autentica y lo redirige de vuelta con un `code` de un solo uso, que recién ahí se
cambia por el token) — fuera del alcance de esta demo self-contained, que se enfoca en el
mecanismo de emisión/validación del JWT.

## 6. Implementación paso a paso

1. El cliente llama a `POST /oauth/token` con `client_id`, `client_secret` y
   `grant_type=client_credentials` ([`TokenController`](./backend/src/main/java/com/ar/laboratory/oauth2/TokenController.java)).
2. El servidor valida las credenciales contra [`ClientStore`](./backend/src/main/java/com/ar/laboratory/oauth2/ClientStore.java)
   (mapa en memoria `client_id → client_secret`).
3. Si son válidas, [`JwtService.issue`](./backend/src/main/java/com/ar/laboratory/oauth2/JwtService.java)
   arma `header.payload`, los codifica en Base64URL y firma con HMAC-SHA256 usando un secreto
   compartido — el resultado es el `access_token`.
4. El cliente guarda el `access_token` y lo manda en `Authorization: Bearer <token>` en cada
   llamada a `GET /api/resource` ([`ResourceController`](./backend/src/main/java/com/ar/laboratory/oauth2/ResourceController.java)).
5. El resource server recalcula la firma esperada con el mismo secreto, la compara en tiempo
   constante y chequea que `exp` no haya pasado — si todo es válido, responde `200`; si no,
   `401`.

## 7. Ejecución local con Docker Compose

```bash
cd patterns-lab/06-seguridad/oauth2
docker compose up --build      # API en :8080

# 1) Pedir un access_token (client_credentials)
curl -s -X POST localhost:8080/oauth/token \
  -H 'Content-Type: application/json' \
  -d '{"client_id":"demo-client","client_secret":"demo-secret","grant_type":"client_credentials"}'
# → {"access_token":"eyJhbGciOiJIUzI1NiIs...","token_type":"Bearer","expires_in":3600}

# 2) Usar el token contra el recurso protegido
TOKEN=$(curl -s -X POST localhost:8080/oauth/token \
  -H 'Content-Type: application/json' \
  -d '{"client_id":"demo-client","client_secret":"demo-secret","grant_type":"client_credentials"}' \
  | grep -o '"access_token":"[^"]*"' | cut -d'"' -f4)

curl -s localhost:8080/api/resource -H "Authorization: Bearer $TOKEN"
# → {"resource":"secret-data","client":"demo-client"}

# 3) Sin token → 401
curl -i localhost:8080/api/resource
# → 401 {"error":"missing_token", ...}

# 4) Credenciales inválidas → 401
curl -i -X POST localhost:8080/oauth/token \
  -H 'Content-Type: application/json' \
  -d '{"client_id":"demo-client","client_secret":"incorrecto","grant_type":"client_credentials"}'
# → 401 {"error":"invalid_client", ...}
```

## 8. Ventajas y desventajas

**Ventajas**
- El cliente nunca reenvía usuario/contraseña en cada llamada: solo un token de corta vida.
- El `access_token` es autocontenido (JWT): el resource server lo valida sin llamar de vuelta al
  authorization server.
- Estándar ampliamente adoptado (RFC 6749), interoperable entre proveedores y lenguajes.

**Desventajas**
- Complejidad adicional: hay que operar un authorization server (o depender de uno externo).
- Los JWT no se revocan individualmente hasta que expiran (sin blacklist, un token robado sigue
  siendo válido durante su TTL).
- El secreto de firma debe protegerse con el mismo cuidado que una contraseña maestra.

## 9. Trade-offs

Se **gana** un modelo de autorización desacoplado, con tokens de corta vida y revocación
implícita por expiración, en vez de credenciales fijas viajando en cada request. Se **resigna**
simplicidad operativa: hay que mantener un authorization server, gestionar secretos de firma y
aceptar que un JWT comprometido es válido hasta que expira. Para demos y sistemas internos de
bajo riesgo, una API key estática puede alcanzar; para integraciones serias y multi-cliente,
OAuth2 es el estándar de facto.

## 10. Referencias

- IETF — *RFC 6749: The OAuth 2.0 Authorization Framework*: https://www.rfc-editor.org/rfc/rfc6749
- IETF — *RFC 7519: JSON Web Token (JWT)*: https://www.rfc-editor.org/rfc/rfc7519
- IETF — *RFC 7515: JSON Web Signature (JWS)*: https://www.rfc-editor.org/rfc/rfc7515
- OAuth.net — *OAuth 2.0 Grant Types*: https://oauth.net/2/grant-types/

---

## Estructura de esta carpeta

```text
oauth2/
├── README.md · docker-compose.yml
├── backend/src/main/java/com/ar/laboratory/oauth2/
│   ├── Oauth2Application.java
│   ├── JwtService.java          # firma/verifica JWT HS256 a mano (javax.crypto.Mac)
│   ├── ClientStore.java         # client_id -> client_secret en memoria
│   ├── TokenController.java     # POST /oauth/token (client_credentials)
│   ├── ResourceController.java  # GET /api/resource (valida Bearer)
│   └── TokenRequest / TokenResponse / ErrorResponse.java
├── backend/src/test/java/.../JwtServiceTest.java
├── documentacion/  # OAUTH2.pptx · ADR.md · Diagrama.mmd
└── extras/postman_collection.json
```


---

<!-- diagrama-mermaid -->
## 📊 Diagrama

```mermaid
%% OAuth2: flujo client_credentials - el cliente obtiene un JWT y lo usa para entrar a un recurso protegido
%% Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256
%% LinkedIn: https://www.linkedin.com/in/soriamaximilianorodrigo/
flowchart TD
    A[Cliente machine-to-machine] -->|POST /oauth/token client_id + client_secret| B[TokenController]
    B --> C{ClientStore valida credenciales}
    C -->|invalidas| D[401 invalid_client]
    C -->|validas| E[JwtService.issue firma HS256] --> F[access_token JWT Bearer expires_in=3600]
    F --> G[Cliente guarda el access_token]
    G -->|GET /api/resource Authorization: Bearer JWT| H[ResourceController]
    H --> I{JwtService.verify firma + exp}
    I -->|invalido o expirado| J[401 invalid_token]
    I -->|valido| K[200 resource: secret-data, client: sub]
    classDef c fill:#0F2A3F,stroke:#14B8A6,color:#fff;
    class K c;
```


---

<!-- deck-preview -->
## 🎞️ Presentación

<p align="center">
  <a href="documentacion/OAUTH2.pdf">
    <img width="70%" src="documentacion/imagenes/deck-preview.png" alt="Deck (primera slide)">
  </a>
</p>

> Deck completo (8 páginas) en [`OAUTH2.pdf`](documentacion/OAUTH2.pdf).
