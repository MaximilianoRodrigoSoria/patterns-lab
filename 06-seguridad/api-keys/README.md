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

# API Keys — autenticar clientes con una credencial simple

> Módulo del *Software Architecture Lab*. Demuestra **un único concepto**: autenticar clientes
> M2M (machine-to-machine) con una credencial estática, el **header `X-API-Key`**, validada por
> un **filtro** contra un store de keys, sin la complejidad de un flujo OAuth2 completo.

**Categoría:** seguridad
**Stack:** Spring Boot 3 · Java 21 · Filtro de servlet propio (sin Spring Security) · Docker Compose
**Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)

---

## Conceptos clave

| Término | Significado |
|---|---|
| **API Key** | Credencial estática (un string opaco) que identifica a un cliente. |
| **`X-API-Key`** | Header convencional donde el cliente manda la key en cada request. |
| **Store de keys** | Registro key → (cliente, rol) contra el que se valida cada petición. |
| **401 Unauthorized** | Respuesta cuando falta la key o no es válida. |

---

## 1. ¿Qué problema resuelve?

Muchas integraciones **M2M** (un servicio llamando a otro, un partner consumiendo tu API) no
necesitan un usuario humano ni un flujo de login: necesitan una forma **simple** de decir "quién
soy" en cada request. Pedir un flujo OAuth2 completo (o gestionar sesiones) para esto es
sobre-ingeniería. La **API Key** resuelve esto con una credencial estática que el cliente manda
en un header, y el servidor valida contra un store.

## 2. ¿Cuándo utilizarlo?

- Integraciones **M2M** internas o con partners (sin usuario humano de por medio).
- APIs de terceros que exponés públicamente (estilo Stripe, Twilio, SendGrid).
- Cuando necesitás identificar al **cliente** (para métricas, cuotas, facturación) sin la
  complejidad de un flujo de autorización completo.
- Prototipos y servicios internos donde OAuth2/mTLS son excesivos.

## 3. ¿Cuándo NO utilizarlo?

- Autenticación de **usuarios finales** (necesitás login, sesiones, MFA: usá OAuth2/OIDC).
- Cuando necesitás **scopes finos** o expiración automática por token (JWT/OAuth2 client credentials).
- Canales de alta sensibilidad donde una key filtrada sea catastrófica y no haya rotación fácil
  (considerá mTLS).
- Si el cliente es un browser: la key quedaría expuesta en el JS/red.

## 4. ¿Qué alternativas existen?

- **OAuth2 client_credentials** — tokens de corta vida, con scopes, emitidos por un authorization server.
- **JWT** — token autocontenido y firmado, verificable sin ida y vuelta a una base.
- **mTLS** — autenticación mutua por certificado a nivel de conexión TLS.

## 5. ¿Cómo funciona internamente?

```
Cliente -> GET /api/data
           header: X-API-Key: key-maxi-123

ApiKeyFilter -> lee X-API-Key -> ApiKeyStore.resolve(key)
                ¿existe en el store?
                  NO  -> 401 {"error":"invalid or missing API key"}
                  SI  -> guarda el cliente en un atributo del request -> sigue la cadena

ApiController -> lee el cliente del atributo -> responde datos + cliente
```

El [`ApiKeyFilter`](./backend/src/main/java/com/ar/laboratory/apikeys/ApiKeyFilter.java) es un
`OncePerRequestFilter` registrado (vía [`FilterConfig`](./backend/src/main/java/com/ar/laboratory/apikeys/FilterConfig.java))
**solo** para `/api/*`, así `/public` queda afuera. El [`ApiKeyStore`](./backend/src/main/java/com/ar/laboratory/apikeys/ApiKeyStore.java)
guarda las keys en memoria (`Map<String, ApiKeyInfo>`) para la demo. **En producción** las keys
nunca se guardan ni comparan en texto plano: se persiste un **hash** (SHA-256 o similar) de la
key, igual que con contraseñas, y se compara el hash de la key recibida. Diagrama en
[`documentacion/Diagrama.mmd`](./documentacion/Diagrama.mmd).

## 6. Implementación paso a paso

1. El cliente incluye el header `X-API-Key: <key>` en cada request a `/api/*`.
2. `ApiKeyFilter` (`OncePerRequestFilter`) intercepta antes de llegar al controller.
3. Si el header falta o la key no está en `ApiKeyStore` → responde `401` con JSON de error y
   corta la cadena (no llega al controller).
4. Si la key es válida → guarda el `client` resuelto en un atributo del request y llama a
   `filterChain.doFilter(...)`.
5. `ApiController` (`GET /api/data`) lee el atributo y devuelve los datos junto con el cliente.
6. `GET /public` no matchea `/api/*`, así que nunca pasa por el filtro.

## 7. Ejecución local con Docker Compose

```bash
cd patterns-lab/06-seguridad/api-keys
docker compose up --build      # API en :8080

curl localhost:8080/public
# {"message":"Este endpoint es publico, no requiere API Key"}

curl -i localhost:8080/api/data
# HTTP/1.1 401
# {"error":"invalid or missing API key"}

curl localhost:8080/api/data -H "X-API-Key: key-maxi-123"
# {"client":"acme-corp","data":["dato-1","dato-2","dato-3"]}

curl localhost:8080/api/data -H "X-API-Key: key-admin-999"
# {"client":"internal","data":["dato-1","dato-2","dato-3"]}
```

## 8. Ventajas y desventajas

**Ventajas**
- Muy simple de implementar y de consumir (un header, nada de flujos).
- Bajo costo operativo: no hace falta un authorization server.
- Fácil de identificar al cliente para métricas, cuotas o facturación.

**Desventajas**
- Credencial estática: si se filtra, sirve hasta que se rote manualmente.
- Sin expiración automática ni scopes finos por defecto.
- Requiere transporte siempre sobre TLS (si no, la key viaja expuesta).

## 9. Trade-offs

Se **gana** simplicidad de implementación y de integración: cualquier cliente HTTP puede mandar
un header. Se **resigna** todo lo que trae un flujo de autorización más rico: expiración
automática, scopes granulares, revocación centralizada, refresh tokens. Para M2M interno o
partners de bajo riesgo, la API Key alcanza; para escenarios con requisitos de seguridad más
finos (expiración, auditoría de scope, rotación automática), conviene OAuth2 client_credentials
o JWT.

## 10. Referencias

- OWASP — *REST Security Cheat Sheet* (autenticación de APIs): https://cheatsheetseries.owasp.org/cheatsheets/REST_Security_Cheat_Sheet.html
- Stripe — *API Keys*: https://docs.stripe.com/keys
- Google Cloud — *API keys best practices*: https://cloud.google.com/docs/authentication/api-keys-best-practices
- Spring — *Filter* (`OncePerRequestFilter`): https://docs.spring.io/spring-framework/docs/current/javadoc-api/org/springframework/web/filter/OncePerRequestFilter.html

---

## Estructura de esta carpeta

```text
api-keys/
├── README.md · docker-compose.yml
├── backend/src/main/java/com/ar/laboratory/apikeys/
│   ├── ApiKeysApplication.java
│   ├── ApiKeyStore.java    # keys en memoria: key -> (cliente, rol)
│   ├── ApiKeyFilter.java   # valida X-API-Key, corta con 401 si no es válida
│   ├── FilterConfig.java   # registra el filtro solo para /api/*
│   └── ApiController.java  # GET /public (abierto) y GET /api/data (protegido)
├── backend/src/test/java/com/ar/laboratory/apikeys/
│   ├── ApiKeyStoreTest.java
│   └── ApiKeyFilterTest.java
├── documentacion/  # API-KEYS.pptx (en outputs) · ADR.md · Diagrama.mmd
└── extras/postman_collection.json
```


---

<!-- diagrama-mermaid -->
## 📊 Diagrama

```mermaid
%% API Keys: filtro que valida X-API-Key contra un store en memoria antes del controller
%% Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256
%% LinkedIn: https://www.linkedin.com/in/soriamaximilianorodrigo/
flowchart TD
    A[Request GET /api/data] --> B[ApiKeyFilter lee header X-API-Key]
    B --> C[ApiKeyStore.resolve key]
    C --> D{Key valida?}
    D -->|No| E[401 - error invalid or missing API key]
    D -->|Si| F[Setea cliente en el request y sigue la cadena]
    F --> G[ApiController responde datos + cliente]
    classDef c fill:#0F2A3F,stroke:#14B8A6,color:#fff;
    class A,B,C,D,E,F,G c;
```


---

<!-- deck-preview -->
## 🎞️ Presentación

<p align="center">
  <a href="documentacion/API-KEYS.pdf">
    <img width="70%" src="documentacion/imagenes/deck-preview.png" alt="Deck (primera slide)">
  </a>
</p>

> Deck completo (8 páginas) en [`API-KEYS.pdf`](documentacion/API-KEYS.pdf).
