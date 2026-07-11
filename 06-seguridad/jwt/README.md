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

# JWT — emisión y verificación de tokens firmados (HS256)

> Módulo del *Software Architecture Lab*. Demuestra **un único concepto**: cómo se
> arma, firma y valida un JSON Web Token con HMAC-SHA256, implementado **a mano**
> (sin librerías como jjwt) para que quede a la vista qué hay realmente adentro de
> un JWT y por qué "está firmado" no significa "está cifrado".

**Categoría:** seguridad
**Stack:** Spring Boot 3 · `javax.crypto` (Mac HmacSHA256) · Jackson · Java 21 · Docker Compose
**Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)

---

## 1. ¿Qué problema resuelve?

Una API stateless necesita saber "quién sos" en cada request sin guardar sesión en el
servidor. JWT resuelve esto empaquetando la identidad (usuario, rol, expiración) en un
token **autocontenido y verificable**: el servidor no necesita consultar una base de
datos ni un store de sesiones para confiar en él, solo recalcular la firma con su
clave secreta y compararla.

## 2. ¿Cuándo utilizarlo?

- APIs stateless consumidas por SPAs, apps móviles o servicio-a-servicio.
- Cuando el servidor no quiere (o no puede, por escalado horizontal) mantener estado
  de sesión compartido entre instancias.
- Para propagar identidad y claims (rol, permisos, tenant) entre microservicios sin
  ida y vuelta a un store central en cada request.
- Access tokens de corta duración en flujos OAuth2/OIDC (Auth0, Okta, Keycloak).

## 3. ¿Cuándo NO utilizarlo?

- Cuando se necesita **revocar** un token individual de forma inmediata: un JWT es
  válido hasta que expira, no hay "borrar sesión" sin infraestructura extra
  (blacklist, tokens de corta vida + refresh, etc.).
- Para guardar datos sensibles: el payload es Base64URL, **no está cifrado** —
  cualquiera con el token puede leerlo (ver jwt.io).
- Aplicaciones monolíticas simples con sesión de servidor tradicional, donde el
  stateless no aporta nada y solo suma complejidad de manejo del secreto.
- Tokens muy grandes (muchos claims): viajan en cada request y pesan la red.

## 4. ¿Qué alternativas existen?

- **Sesiones/cookies de servidor**: el servidor guarda el estado (store en memoria,
  Redis); la cookie solo lleva un id opaco. Revocación instantánea, pero requiere
  estado compartido entre instancias.
- **OAuth2 / OIDC completo**: JWT es una pieza (el formato del access/id token)
  dentro de un protocolo más amplio con authorization server, scopes y refresh
  tokens (ver módulo `oauth2` de este lab).
- **PASETO** (Platform-Agnostic Security Tokens): propuesto como alternativa a JWT
  para evitar errores comunes de implementación (p. ej. el algoritmo `"alg":"none"`);
  formato más rígido y con menos "superficie" para configurar mal.
- **Opaque tokens**: un id aleatorio sin estructura, validado contra un store central
  (introspection endpoint) — stateful, pero revocable al instante.

## 5. ¿Cómo funciona internamente?

Un JWT es tres partes Base64URL separadas por puntos: `header.payload.signature`.

```
header  = {"alg":"HS256","typ":"JWT"}                       → Base64URL
payload = {"sub":"maxi","role":"USER","iat":...,"exp":...}  → Base64URL
signature = HMAC-SHA256(header + "." + payload, secreto)    → Base64URL
```

El token final es `Base64URL(header) + "." + Base64URL(payload) + "." + Base64URL(signature)`.
Para **verificar**, el servidor vuelve a calcular el HMAC de `header.payload` con su
secreto y lo compara (en tiempo constante) contra la firma recibida: si difieren
(token manipulado) o si `exp` ya pasó, el token se rechaza.

**HS256 vs RS256:** HS256 usa una clave **simétrica** — la misma clave firma y
verifica, así que todo servicio que valide tokens debe conocer el secreto (riesgo si
se filtra, y acopla a todos los verificadores). RS256 usa un par **asimétrico**: el
emisor firma con la clave privada y cualquiera puede verificar con la clave pública,
sin poder falsificar tokens — el patrón típico de un Identity Provider (Auth0,
Keycloak) que expone su clave pública vía JWKS.

Diagrama de flujo completo en [`documentacion/Diagrama.mmd`](./documentacion/Diagrama.mmd).

> **Importante:** el payload **no está cifrado**, solo codificado en Base64URL — es
> trivialmente legible por cualquiera que tenga el token. HS256 garantiza
> *integridad* (nadie lo modificó sin el secreto), no *confidencialidad*.

## 6. Implementación paso a paso

1. **`JwtService`** [`JwtService.java`](./backend/src/main/java/com/ar/laboratory/jwt/JwtService.java):
   el corazón del módulo.
   - `issue(username, role, ttlSeconds)`: arma el payload (`sub`, `role`, `iat`,
     `exp`), lo codifica en Base64URL, lo concatena con el header (también
     Base64URL) y firma `header.payload` con `Mac.getInstance("HmacSHA256")`.
   - `verify(token)`: separa el token en sus tres partes, recalcula la firma
     esperada, la compara en tiempo constante contra la recibida y chequea `exp`.
     Devuelve `Optional<Claims>` — vacío si algo no cierra.
2. **`UserStore`** [`UserStore.java`](./backend/src/main/java/com/ar/laboratory/jwt/UserStore.java):
   store en memoria con dos usuarios de ejemplo (`maxi`/`secret` rol `USER`,
   `admin`/`admin` rol `ADMIN`).
3. **`AuthController`** [`AuthController.java`](./backend/src/main/java/com/ar/laboratory/jwt/AuthController.java):
   `POST /login` valida credenciales contra `UserStore` y, si son correctas, emite
   el JWT vía `JwtService.issue(...)`. Endpoint **público**.
4. **`JwtAuthFilter`** [`JwtAuthFilter.java`](./backend/src/main/java/com/ar/laboratory/jwt/JwtAuthFilter.java):
   `OncePerRequestFilter` que lee el header `Authorization: Bearer <jwt>`, lo valida
   con `JwtService.verify(...)` y, si es válido, deja usuario y rol como atributos
   del request; si falta o es inválido, responde 401 sin llegar al controller.
5. **`FilterConfig`** [`FilterConfig.java`](./backend/src/main/java/com/ar/laboratory/jwt/FilterConfig.java):
   registra `JwtAuthFilter` con un `FilterRegistrationBean` mapeado **solo a `/me`**
   (a propósito no es un `@Component`, para que no se autoaplique a toda la app y
   `/login` quede público).
6. **`MeController`** [`MeController.java`](./backend/src/main/java/com/ar/laboratory/jwt/MeController.java):
   `GET /me` lee los atributos que dejó el filtro y devuelve `{user, role}`.

## 7. Ejecución local con Docker Compose

```bash
cd patterns-lab/06-seguridad/jwt
docker compose up --build      # API en :8080

# 1) Login: obtener el JWT
curl -s -X POST localhost:8080/login \
  -H 'Content-Type: application/json' \
  -d '{"username":"maxi","password":"secret"}'
# → {"token":"eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJtYXhpIiwi..."}

# 2) /me sin token → 401
curl -i localhost:8080/me

# 3) /me con el token del paso 1
TOKEN=<pegar el token de arriba>
curl -s localhost:8080/me -H "Authorization: Bearer $TOKEN"
# → {"user":"maxi","role":"USER"}
```

Podés pegar el token en [jwt.io](https://jwt.io) para ver el header y el payload
decodificados (no hace falta el secreto para leerlos, solo para verificarlos).

## 8. Ventajas y desventajas

**Ventajas**
- Stateless: ninguna consulta a store de sesiones para autenticar cada request.
- Autocontenido: el token trae la identidad y los claims necesarios.
- Estándar (RFC 7519) con soporte nativo en prácticamente todo lenguaje/framework.

**Desventajas**
- No hay revocación inmediata: un token robado sigue siendo válido hasta su `exp`.
- El payload es legible por cualquiera (no cifrado); no poner datos sensibles ahí.
- Con HS256, el secreto debe compartirse entre todo servicio que valide tokens.

## 9. Trade-offs

Se **gana** escalabilidad horizontal trivial (cualquier instancia valida sin
coordinarse con otras) y menor acoplamiento a infraestructura de sesión. Se
**resigna** la capacidad de revocar un token puntual sin mecanismos adicionales
(listas de revocación, tokens de vida muy corta + refresh tokens, versión de
usuario en el claim). La decisión de diseño central es: *stateless* a cambio de
*revocación diferida*.

## 10. Referencias

- RFC 7519 — *JSON Web Token (JWT)*: https://www.rfc-editor.org/rfc/rfc7519
- jwt.io — *Debugger* y librerías por lenguaje: https://jwt.io
- RFC 2104 — *HMAC: Keyed-Hashing for Message Authentication*: https://www.rfc-editor.org/rfc/rfc2104
- OWASP — *JSON Web Token Cheat Sheet*: https://cheatsheetseries.owasp.org/cheatsheets/JSON_Web_Token_for_Java_Cheat_Sheet.html

---

## Estructura de esta carpeta

```text
jwt/
├── README.md
├── docker-compose.yml
├── backend/
│   ├── build.gradle · Dockerfile · settings.gradle
│   └── src/main/java/com/ar/laboratory/jwt/
│       ├── JwtApplication.java
│       ├── JwtService.java          # firma/verificación HMAC-SHA256 a mano
│       ├── UserStore.java           # usuarios en memoria
│       ├── AuthController.java      # POST /login (público)
│       ├── MeController.java        # GET /me (protegido)
│       ├── JwtAuthFilter.java       # OncePerRequestFilter, valida el Bearer
│       ├── FilterConfig.java        # FilterRegistrationBean → solo "/me"
│       └── LoginRequest/LoginResponse/MeResponse/ErrorResponse.java (records)
│   └── src/test/java/.../JwtServiceTest.java
├── documentacion/
│   ├── ADR.md
│   └── Diagrama.mmd
└── extras/
    └── postman_collection.json
```


---

<!-- diagrama-mermaid -->
## 📊 Diagrama

```mermaid
%% Emision y verificacion de JWT HS256 (firmado a mano)
%% Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256
%% LinkedIn: https://www.linkedin.com/in/soriamaximilianorodrigo/
flowchart TD
    A[Cliente] -->|"POST /login {username, password}"| B[AuthController]
    B --> C{UserStore.isValid?}
    C -- No --> D["401 Credenciales invalidas"]
    C -- Si --> E["JwtService.issue: header.payload firmado HMAC-SHA256"]
    E --> F["200 token JWT HS256"]
    F --> G["Cliente guarda el token"]
    G -->|"GET /me  Authorization: Bearer token"| H[JwtAuthFilter]
    H --> I{"Header Bearer presente?"}
    I -- No --> J["401 Falta Authorization"]
    I -- Si --> K["JwtService.verify: firma + exp"]
    K --> L{"Firma valida y no expirado?"}
    L -- No --> M["401 Token invalido o expirado"]
    L -- Si --> N["Request.attribute user y role"]
    N --> O[MeController]
    O --> P["200 {user, role}"]

    class A,G,F,P c
    class B,H,O c
    class E,K,N c
    class D,J,M c
    classDef c fill:#0F2A3F,stroke:#14B8A6,color:#fff;
```


---

<!-- deck-preview -->
## 🎞️ Presentación

<p align="center">
  <a href="documentacion/JWT.pdf">
    <img width="70%" src="documentacion/imagenes/deck-preview.png" alt="Deck (primera slide)">
  </a>
</p>

> Deck completo (8 páginas) en [`JWT.pdf`](documentacion/JWT.pdf).
