# ADR-001 — Saga por orquestación para la creación de pedido

- **Estado:** Aceptado
- **Fecha:** 2026-07-06
- **Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)
- **Contexto del módulo:** `patterns-lab/01-arquitectura/saga`

## Contexto

Crear un pedido involucra tres servicios con bases de datos propias (pago, inventario,
envío). No existe una transacción ACID única que los abarque. Un fallo tardío (p. ej. el
envío) tras haber cobrado y reservado stock dejaría el sistema en un estado inconsistente.

## Decisión

Modelar la operación como una **saga por orquestación**: un orquestador central ejecuta los
pasos como transacciones locales en secuencia y, ante un fallo, ejecuta las **transacciones
compensatorias** de los pasos ya completados en **orden inverso**. El resultado es
consistencia eventual, sin commit distribuido (2PC).

Cada paso implementa un contrato común (`execute` / `compensate`) y declara su orden con
`@Order`; el orquestador es agnóstico de los pasos concretos.

## Alternativas consideradas

1. **2PC / XA** — atómico pero con bloqueos, mala escalabilidad y acoplamiento; descartado.
2. **Saga por coreografía** — sin coordinador; cada servicio reacciona a eventos. Menor
   acoplamiento central pero el flujo global es más difícil de seguir y depurar. Se elige
   orquestación por claridad didáctica y control del flujo.
3. **Transacción local única** — inaplicable: los datos viven en servicios distintos.

## Consecuencias

**Positivas**
- Consistencia entre servicios sin bloqueos distribuidos; mejor escalabilidad.
- Flujo explícito y auditable (traza de ejecución y compensaciones).
- Pasos desacoplados del orquestador vía el contrato `SagaStep`.

**Negativas / riesgos**
- Consistencia eventual: hay estados intermedios observables.
- Cada paso requiere una compensación correcta e **idempotente**.
- El orquestador es un punto central; hay que evitar que acumule lógica de negocio.
- Se necesita estrategia para compensaciones que fallan (reintentos / dead-letter / alerta).

## Cumplimiento

- El orquestador compensa en orden inverso y sólo los pasos completados.
- Los pasos son `@Component` con `@Order`; agregar/quitar pasos no cambia el orquestador.
- La demo es en memoria para aislar el concepto; en producción cada paso llamaría a su
  servicio y la saga persistiría su estado para tolerar caídas.
