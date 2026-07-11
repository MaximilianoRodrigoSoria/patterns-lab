# ADR-001 — Caché de métodos con AOP (`@Cacheable` propia)

- **Estado:** Aceptado
- **Fecha:** 2026-07-07
- **Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)
- **Contexto del módulo:** `patterns-lab/07-aop/aop-cache`

## Contexto del módulo

Módulo didáctico y auto-contenido de la categoría **07 · AOP**. Muestra cómo cachear el
resultado de un método (memoización) con un aspecto, en vez de intercalar lógica de caché en el
código de negocio.

## Contexto

Métodos costosos se invocan repetidamente con los mismos argumentos y recalculan lo mismo.
Escribir la caché a mano en cada método es repetitivo y ruidoso.

## Decisión

Definir la anotación propia **`@Cacheable`** y un **`@Aspect`** con advice **`@Around`** y
pointcut `@annotation(cacheable)` que construye una clave con `namespace + args`, y usa un
`ConcurrentHashMap`: en HIT devuelve el valor sin `proceed()`, en MISS ejecuta, guarda y devuelve.
Se llevan contadores `AtomicLong` de hits/misses. El aspecto se activa por `@ConditionalOnProperty`
(`aop.cache.enabled`).

## Alternativas consideradas

1. **Memoización manual** por método — descartada por repetición.
2. **Spring Cache + Caffeine/Redis** — la opción de producción (TTL, tamaño, distribución); aquí se
   implementa el patrón a mano con fines didácticos.
3. **Sin caché** — recalcular siempre; inviable para métodos caros y frecuentes.

## Consecuencias

**Positivas**
- Menos latencia y carga en métodos repetidos.
- Lógica de caché centralizada; negocio limpio.
- Métricas de hit/miss disponibles.

**Negativas / riesgos**
- Sin invalidación/TTL: posible dato obsoleto.
- Caché local (no distribuida).
- Clave dependiente del `toString` de los argumentos.

## Cumplimiento

- Solo se cachean métodos deterministas anotados con `@Cacheable`.
- La demo evidencia el HIT con `sleep` + `computedAtMillis` estable.
- El aspecto es desactivable por propiedad, sin tocar código.
