# ADR-001 — Autorización transversal con AOP (`@RequiresRole`)

- **Estado:** Aceptado
- **Fecha:** 2026-07-07
- **Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)
- **Contexto del módulo:** `patterns-lab/07-aop/aop-security`

## Contexto del módulo

Módulo didáctico y auto-contenido de la categoría **07 · AOP**. Muestra cómo aplicar una
preocupación transversal —la **autorización por rol**— con un aspecto, en lugar de repetir
chequeos imperativos en cada método.

## Contexto

La autorización suele implementarse como un `if (rol != ADMIN) throw` al inicio de muchos
métodos: código repetido, fácil de olvidar y que ensucia la lógica de negocio. Se busca una
forma **declarativa, centralizada y auditable** de exigir un rol.

## Decisión

Definir la anotación propia **`@RequiresRole("ADMIN")`** y un **`@Aspect`** con advice
**`@Before`** y pointcut `@annotation(requiresRole)` que compara el rol actual (resuelto del
header `X-Role` y guardado en un `ThreadLocal` por un `OncePerRequestFilter`) contra el exigido,
lanzando **HTTP 403** cuando no coincide. El aspecto se activa por `@ConditionalOnProperty`
(`aop.security.enabled`).

## Alternativas consideradas

1. **Chequeos imperativos** en cada método — descartado por repetición y ruido.
2. **Spring Security `@PreAuthorize`** — la opción de producción; aquí se implementa el patrón a
   mano con fines didácticos para exponer el mecanismo AOP.
3. **Autorización solo en el borde** (gateway) — insuficiente para reglas a nivel de método.

## Consecuencias

**Positivas**
- Política de acceso centralizada, declarativa y auditable.
- Negocio libre de código de seguridad.
- Consistencia: misma regla en todos los puntos anotados.

**Negativas / riesgos**
- Solo intercepta vía proxy (no *self-invocation*).
- Menos flexible que SpEL para reglas basadas en el dato.
- Depende de recordar anotar los métodos sensibles.

## Cumplimiento

- Los métodos sensibles llevan `@RequiresRole`; el negocio no contiene `if` de rol.
- El rol se resuelve una sola vez (filtro) y se limpia el `ThreadLocal` por request.
- El aspecto es configurable/desactivable por propiedad, sin tocar código.
