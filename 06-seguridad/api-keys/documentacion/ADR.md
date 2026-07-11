# ADR-001 — Autenticar clientes M2M con API Key + filtro propio

- **Estado:** Aceptado
- **Fecha:** 2026-07-07
- **Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)
- **Contexto del módulo:** `patterns-lab/06-seguridad/api-keys`

## Contexto

Necesitamos que clientes M2M (servicios internos, partners) puedan autenticarse contra la API sin
la complejidad de un flujo OAuth2 completo ni de gestionar sesiones de usuario. Buscamos algo
simple de emitir, de validar y de consumir desde cualquier cliente HTTP.

## Decisión

Autenticar por **API Key**: el cliente manda el header `X-API-Key` en cada request. Un filtro de
servlet propio (`ApiKeyFilter`, `OncePerRequestFilter`), registrado solo para `/api/*`, valida la
key contra un store (`ApiKeyStore`, en memoria para la demo — en producción, hash de la key
persistido en base de datos). Si falta la key o no es válida, responde `401` con un JSON de error
y corta la cadena; si es válida, deja el cliente resuelto disponible para el controller. No se usa
Spring Security: el filtro cubre el caso sin el peso de un framework de seguridad completo.

## Alternativas consideradas

1. **OAuth2 client_credentials** — más robusto (expiración, scopes) pero requiere un
   authorization server; sobre-ingeniería para el caso simple.
2. **JWT propio** — autocontenido y verificable sin ida y vuelta, pero agrega la gestión de
   firmado/verificación y rotación de claves; más complejidad que la que el caso pedía.
3. **mTLS** — fuerte pero operacionalmente pesado (gestión de certificados por cliente).
4. **Spring Security con un `AuthenticationProvider` custom** — resuelve lo mismo pero con más
   código de infraestructura; para este módulo se prefirió un filtro simple y explícito.

## Consecuencias

**Positivas**
- Implementación mínima: un filtro + un store: fácil de entender y de extender.
- Bajo costo operativo: no hace falta un authorization server ni gestión de certificados.
- El cliente resuelto queda disponible para el resto del pipeline (métricas, cuotas, logs).

**Negativas / riesgos**
- Sin expiración automática ni scopes finos: si se necesita, hay que agregarlo a mano.
- Credencial estática: una key filtrada es válida hasta que se rote manualmente.
- Requiere TLS siempre: sin eso, la key viaja expuesta en cada request.

## Cumplimiento

- El filtro corta con `401` toda petición a `/api/*` sin `X-API-Key` válido.
- `/public` queda fuera del filtro (solo matchea `/api/*`).
- En producción, las keys se guardan y comparan como **hash**, nunca en texto plano.
