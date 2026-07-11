# ADR-001 — Autenticación y autorización con Spring Security (Basic + roles)

- **Estado:** Aceptado
- **Fecha:** 2026-07-07
- **Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)
- **Contexto del módulo:** `patterns-lab/06-seguridad/spring-security`

## Contexto

Necesitamos un mecanismo estándar y declarativo para proteger endpoints por rol, sin escribir a
mano el parseo de credenciales ni el chequeo de permisos en cada controller. La demo debe ser
auto-contenida (sin depender de una base de datos o de un proveedor de identidad externo).

## Decisión

Usar **Spring Security** con un `SecurityFilterChain` declarativo: usuarios provistos por un
`InMemoryUserDetailsManager` (dos usuarios de demo, `user` y `admin`, cada uno con un único rol),
autenticación vía **HTTP Basic** y autorización por **rol** (`hasRole`) sobre `/user` y `/admin`,
dejando `/public` abierto con `permitAll`.

## Alternativas consideradas

1. **Filtros propios** (`OncePerRequestFilter` a mano) — más control, mucho más código
   repetitivo y superficie de error; se descarta para un caso estándar de RBAC.
2. **Auth delegada al API Gateway** — mueve el chequeo al borde (módulo `api-gateway`); útil en
   arquitecturas de microservicios, pero no reemplaza la necesidad de que cada servicio pueda
   defenderse por sí mismo (defensa en profundidad).
3. **JWT / OAuth2 desde el día uno** — resuelve mejor SPAs/móviles y SSO, pero agrega
   complejidad (emisión, expiración, revocación) innecesaria para este módulo introductorio; se
   deja para los módulos `jwt`, `oauth2` y `keycloak` de esta misma categoría.

## Consecuencias

**Positivas**
- Configuración centralizada y legible en un único `SecurityFilterChain`.
- Modelo (`UserDetailsService`, `PasswordEncoder`, `AuthenticationManager`) extensible hacia
  JWT/OAuth2 sin rehacer la arquitectura.
- Sin infraestructura adicional: corre en un único contenedor.

**Negativas / riesgos**
- `InMemoryUserDetailsManager` no es apto para producción: usuarios hardcodeados, sin
  persistencia ni gestión de altas/bajas.
- HTTP Basic reenvía credenciales en cada request; requiere TLS en cualquier entorno real.
- No cubre SSO ni identidad delegada a terceros.

## Cumplimiento

- Las contraseñas se almacenan siempre codificadas con `BCryptPasswordEncoder`, nunca en texto
  plano, incluso en la demo.
- `/public` y el health check del actuator son las únicas rutas sin autenticación.
- Toda ruta no listada explícitamente exige, como mínimo, `authenticated()` (fail-closed).
