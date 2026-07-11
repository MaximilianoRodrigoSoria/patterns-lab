# ADR-001 — Correlation ID por request con MDC y propagación por header

- **Estado:** Aceptado
- **Fecha:** 2026-07-06
- **Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)
- **Contexto del módulo:** `patterns-lab/05-observabilidad/correlation-id`

## Contexto

Las trazas de una misma operación de negocio quedan repartidas entre servicios, hilos y
líneas de log sin ningún hilo conductor. Diagnosticar un incidente exige poder aislar
*todas* las líneas que pertenecen a una única request.

## Decisión

Asignar a cada request un **correlation-id** (header `X-Correlation-Id`, o un UUID generado
si no viene), almacenarlo en el **MDC** de SLF4J bajo la clave `correlationId`, imprimirlo en
cada línea de log vía el patrón `%X{correlationId}` de Logback, y **propagarlo** a los
servicios downstream con un interceptor de `RestClient`. Un `OncePerRequestFilter` con
`HIGHEST_PRECEDENCE` gestiona el ciclo de vida y **limpia el MDC** al finalizar.

## Alternativas consideradas

1. **No correlacionar** — descartado: diagnóstico inviable en sistemas distribuidos.
2. **OpenTelemetry / Micrometer Tracing** — más completo (spans, tiempos), pero mayor
   complejidad; se difiere a un módulo específico. El correlation-id es el primer escalón.
3. **Header `traceparent` (W3C)** — estándar; se documenta como evolución natural. Para el
   ejemplo mínimo se usa `X-Correlation-Id` por su simplicidad didáctica.

## Consecuencias

**Positivas**
- Trazabilidad de punta a punta con muy poco código.
- Interoperable (header estándar de facto) y base para tracing avanzado.
- El id se expone en la respuesta, útil para soporte al cliente.

**Negativas / riesgos**
- Obligatorio limpiar el MDC (fuga de ids entre requests del pool de hilos si no se hace).
- No se propaga automáticamente a hilos asíncronos/reactivos: requiere manejo explícito.
- Cada servicio debe incluir el filtro; conviene una librería común compartida.

## Relación con otros módulos

Complementa a `aop-logging`: el commonLogging define *qué* se loguea; el correlation-id
asegura que esas trazas compartan un id y que viaje entre servicios. Es el paso previo a un
módulo de `distributed-tracing` con OpenTelemetry.
