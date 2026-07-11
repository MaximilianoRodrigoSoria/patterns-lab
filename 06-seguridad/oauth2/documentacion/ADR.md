# ADR-001 — Emitir y validar JWT HS256 propios para el flujo client_credentials

- **Estado:** Aceptado
- **Fecha:** 2026-07-07
- **Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)
- **Contexto del módulo:** `patterns-lab/06-seguridad/oauth2`

## Contexto

Necesitamos demostrar, de forma self-contained (sin un authorization server externo como
Keycloak/Auth0), el flujo OAuth2 más simple para comunicación **machine-to-machine**:
`client_credentials` (RFC 6749 §4.4). Un cliente se autentica con `client_id` + `client_secret`
directamente contra el authorization server (no hay usuario ni navegador de por medio) y recibe
un `access_token` que después presenta ante un recurso protegido.

Para que el módulo no dependa de infraestructura externa ni de librerías de JWT (que ocultarían
el mecanismo), se decide implementar el token endpoint y la validación del token **a mano**,
dentro del propio backend de la demo.

## Decisión

Implementar un `TokenController` (`POST /oauth/token`) que valida `client_id`/`client_secret`
contra un `ClientStore` en memoria y, si son válidos, emite un **JWT HS256 firmado a mano** con
`JwtService` — usando `javax.crypto.Mac` con `HmacSHA256` y Base64URL sin padding, sin ninguna
librería de JWT (ni jjwt ni nimbus). El token codifica `sub` (el `client_id`), `iat` y `exp`
(TTL de 3600 segundos).

Un `ResourceController` (`GET /api/resource`) exige `Authorization: Bearer <jwt>`, delega en
`JwtService.verify()` para chequear firma y expiración, y responde `401` si falta el header, el
token está mal formado, la firma no coincide o ya expiró.

No se implementa el flujo `authorization_code` (con redirect y consentimiento del usuario): queda
documentado por contraste en el README, pero fuera del alcance de esta demo.

## Alternativas consideradas

1. **Usar una librería de JWT (jjwt / nimbus-jose-jwt)** — más robusto y production-ready, pero
   oculta el mecanismo de firma/verificación que es justamente lo que este módulo enseña.
2. **Delegar en un authorization server real (Keycloak)** — es el enfoque correcto en producción
   (ver el módulo [`keycloak`](../keycloak)), pero requiere infraestructura extra y no es
   self-contained para una demo de un solo concepto.
3. **Tokens opacos + introspección** — evita exponer el mecanismo de firma, pero agrega una
   llamada de red por cada validación; no aplica al objetivo didáctico de mostrar un JWT.

## Consecuencias

**Positivas**

- Demo 100% self-contained: `docker compose up` levanta authorization server + resource server
  en un solo proceso, sin dependencias externas.
- El mecanismo de firma/verificación queda completamente visible y auditable en `JwtService`.
- El JWT es autocontenido: el resource server valida sin volver a golpear al authorization
  server (a diferencia de un token opaco).

**Negativas / riesgos**

- El secreto HMAC está hardcodeado en el código — **solo aceptable para esta demo**; en
  producción debe venir de un secret manager / variable de entorno y rotarse.
- No hay revocación de tokens: un JWT válido lo es hasta que expira (no hay blacklist).
- El parsing de JSON del payload es minimalista (regex), suficiente porque el propio servicio
  genera el payload con formato fijo — no es un parser JSON de propósito general.
- No se implementa `authorization_code`, `refresh_token` ni scopes/claims de autorización fina.

## Cumplimiento

- `POST /oauth/token` solo acepta `grant_type=client_credentials`; cualquier otro valor responde
  `400 unsupported_grant_type`.
- Credenciales inválidas responden `401 invalid_client` (RFC 6749 §5.2).
- `GET /api/resource` sin `Authorization: Bearer` o con token inválido/expirado responde `401`.
- La comparación de firma en `JwtService.verify()` usa `MessageDigest.isEqual` (tiempo
  constante) para no filtrar información por timing attacks.
