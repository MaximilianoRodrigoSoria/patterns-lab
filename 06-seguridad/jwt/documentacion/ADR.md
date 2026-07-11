# ADR-001 — JWT HS256 firmado y verificado a mano, sesión stateless

- **Estado:** Aceptado
- **Fecha:** 2026-07-07
- **Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)
- **Contexto del módulo:** `patterns-lab/06-seguridad/jwt`

## Contexto

Se necesita un mecanismo de autenticación stateless para una API REST: el servidor no
debe depender de un store de sesiones compartido para saber quién hace cada request,
y debe poder escalar horizontalmente sin coordinación adicional entre instancias.
Además, el módulo tiene fin didáctico: mostrar qué es realmente un JWT (tres partes
Base64URL firmadas con HMAC) sin la caja negra de una librería de terceros.

## Decisión

Implementar JWT **HS256** (HMAC-SHA256) firmado y verificado **a mano** con
`javax.crypto.Mac` del JDK y `Base64.getUrlEncoder().withoutPadding()`, sin sumar
dependencias como jjwt. `POST /login` valida credenciales contra un `UserStore` en
memoria y emite un token con claims `sub`, `role`, `iat`, `exp`. `GET /me` queda
protegido por un `OncePerRequestFilter` (`JwtAuthFilter`) registrado explícitamente
con `FilterRegistrationBean` y mapeado **solo** a `/me`, de forma que `/login`
permanezca público sin necesidad de una lista de exclusiones.

## Alternativas consideradas

1. **jjwt / java-jwt (librería)** — descartado para este módulo: el objetivo es
   didáctico, mostrar la mecánica interna (header/payload/signature, HMAC, Base64URL)
   en vez de delegarla en una API de alto nivel. En un proyecto productivo, usar una
   librería madura es la elección correcta.
2. **Sesiones de servidor + cookie** — descartado como default: requiere store de
   sesión compartido entre instancias (Redis) para escalar horizontalmente; se
   documenta como alternativa cuando se necesita revocación inmediata.
3. **RS256 (asimétrico)** — más apropiado cuando el emisor y los verificadores son
   servicios distintos (Identity Provider externo); para este módulo, con emisor y
   verificador en el mismo proceso, HS256 simétrico es suficiente y más simple.
4. **PASETO** — alternativa moderna a JWT con menos superficie de configuración
   insegura; se documenta en el README como referencia, no se implementa.

## Consecuencias

**Positivas**
- Cero estado de sesión en el servidor: cualquier instancia valida sin coordinarse.
- Mecánica de firma completamente visible y auditable (sin dependencias externas).
- Estándar (RFC 7519) interoperable con cualquier cliente o gateway.

**Negativas / riesgos**
- Sin revocación inmediata: un token comprometido sigue siendo válido hasta `exp`.
  Mitigación aplicada: TTL corto (15 minutos) en `AuthController`.
- El secreto HS256 es compartido entre emisor y verificador; si se filtra, cualquiera
  puede firmar tokens válidos. Mitigación: en producción, secret manager + rotación.
- El payload no está cifrado (solo Base64URL): no debe llevar datos sensibles.

## Cumplimiento

- `JwtServiceTest` cubre el roundtrip válido, la detección de firma manipulada y el
  rechazo por expiración.
- `JwtAuthFilter` está mapeado únicamente a `/me` vía `FilterConfig`, verificado
  manualmente con los `curl` documentados en el README (sección 7).
