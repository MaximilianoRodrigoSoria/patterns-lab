# ADR-001 — Keycloak como Identity Provider, Spring como Resource Server

- **Estado:** Aceptado
- **Fecha:** 2026-07-07
- **Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)
- **Contexto del módulo:** `patterns-lab/06-seguridad/keycloak`

## Contexto

Necesitamos autenticar y autorizar usuarios sin acoplar al backend la gestión de contraseñas,
sesiones ni el ciclo de vida de identidades. Delegar esto a un proveedor de identidad (IdP)
externo evita reinventar login, MFA, recuperación de contraseña y almacenamiento seguro de
credenciales, y permite centralizar la política de acceso para múltiples servicios/clientes.

## Decisión

Usar **Keycloak** como Identity Provider (OIDC/OAuth2) y configurar Spring como **Resource
Server** (`spring-boot-starter-oauth2-resource-server`), que valida los JWT recibidos contra el
realm de Keycloak vía `issuer-uri`: descarga el JWKS del realm, valida la firma con la clave
pública, y verifica issuer y expiración. Los roles de negocio viajan en el claim
`realm_access.roles` del token y se mapean a authorities `ROLE_*` con un
`JwtAuthenticationConverter` propio, habilitando `@PreAuthorize("hasRole('USER')")` a nivel de
método. El backend no persiste usuarios ni contraseñas: toda la identidad vive en Keycloak.

## Alternativas consideradas

1. **JWT propio (emitido por el backend)** — sin dependencias externas, pero hay que construir y
   mantener login, hashing de contraseñas, refresh tokens, MFA y revocación a mano.
2. **Auth0 / Okta / AWS Cognito** — IdPs administrados equivalentes en el modelo (OIDC), con costo
   por usuario/mes y menor control sobre dónde corre el servicio.
3. **API Keys** (módulo `api-keys`) — adecuado para service-to-service, no para identidad de
   usuarios finales con roles y sesiones.

## Consecuencias

**Positivas**
- No se maneja login, contraseñas ni sesiones propias: menor superficie de ataque.
- SSO real entre múltiples aplicaciones que confíen en el mismo realm.
- Roles, MFA, federación (LDAP/AD/Google) y consola de administración out-of-the-box.
- El backend solo necesita el `issuer-uri`: la validación de JWT es configuración, no código.

**Negativas / riesgos**
- Nueva pieza de infraestructura para operar (Keycloak) con su propia base de datos y HA.
- Latencia y disponibilidad del IdP se vuelven una dependencia crítica del login.
- Requiere configurar correctamente realm, client y roles antes de poder emitir tokens.

## Cumplimiento

- El backend nunca ve ni almacena contraseñas: solo valida JWT.
- `issuer-uri` apunta siempre al realm `patterns-lab`; en Docker Compose el backend valida contra
  `http://keycloak:8080/realms/patterns-lab` (red interna), mientras que el navegador y `curl`
  hablan con Keycloak vía `http://localhost:8081`.
- Los roles de autorización se derivan únicamente de `realm_access.roles` del token, nunca de un
  parámetro de la request.
