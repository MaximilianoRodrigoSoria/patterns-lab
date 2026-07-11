# ADR-001 — Logging transversal (request/response/exception) mediante AOP

- **Estado:** Aceptado
- **Fecha:** 2026-07-06
- **Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)
- **Contexto del módulo:** `patterns-lab/07-aop/aop-logging`

## Contexto

Los servicios necesitan trazas consistentes de entrada, salida y errores de sus métodos
para diagnóstico y auditoría. Implementarlo con `log.info(...)` y `try/catch` en cada clase
genera código duplicado, ruido en la lógica de negocio y formatos de traza divergentes
entre servicios y entre desarrolladores.

## Decisión

Implementar el logging como una **preocupación transversal** usando **Programación
Orientada a Aspectos (AOP)** con Spring AOP. Se define un único aspecto `@Aspect`
(**commonLogging**) con un advice `@Around` sobre un pointcut que selecciona los métodos
públicos del paquete base. El aspecto emite tres eventos —REQUEST, RESPONSE, EXCEPTION— en
formato JSON, de forma asíncrona, y se activa/parametriza por propiedades `aop.logging.*`.

Se acompaña de una anotación opcional `@CommonsLogging(tag, type, path)` para enriquecer la
traza con metadatos de negocio.

## Alternativas consideradas

1. **Logging manual por clase** — descartado: duplicación y trazas inconsistentes.
2. **Filtro / Interceptor HTTP** — cubre solo el borde web; no ve llamadas entre capas.
3. **Decorator/Proxy manual por servicio** — explícito pero verboso y repetitivo.
4. **AOP con un aspecto central (elegido)** — un solo punto de definición, aplicación
   declarativa, activable por configuración y no invasivo para el negocio.

## Consecuencias

**Positivas**
- Lógica de negocio libre de código de logging.
- Formato de traza homogéneo y centralizado; un único lugar donde evolucionarlo.
- Se enciende/apaga y se ajusta por ambiente sin recompilar (`@ConditionalOnProperty`).
- El aspecto es resiliente: si falla, no interrumpe la ejecución del método original.

**Negativas / riesgos**
- Comportamiento "invisible" en el flujo lineal del código (curva de aprendizaje).
- Limitaciones del proxy: no intercepta métodos privados/finales ni self-invocation.
- Riesgo de exponer datos sensibles si el pointcut es demasiado amplio → mitigar excluyendo
  tipos con PII o enmascarando campos.
- Pequeño overhead de interceptación (acotado por el logging asíncrono).

## Cumplimiento

- El aspecto vive aislado en `shared/logging` y no es referenciado por el negocio.
- Controllers y services del ejemplo no contienen ninguna línea de logging.
- La configuración por defecto en `application.yml` deja `enabled: true` solo para la demo.
