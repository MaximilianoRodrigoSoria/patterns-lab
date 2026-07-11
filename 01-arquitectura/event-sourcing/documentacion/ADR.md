# ADR-001 — Persistir eventos (event sourcing) en vez de estado mutable

- **Estado:** Aceptado
- **Fecha:** 2026-07-06
- **Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)
- **Contexto del módulo:** `patterns-lab/01-arquitectura/event-sourcing`

## Contexto

Para una cuenta con movimientos (depósitos, extracciones), guardar solo el saldo actual
pierde la historia: no se puede auditar cómo se llegó a ese saldo ni reconstruir estados
pasados. En dominios financieros la historia es un requisito, no un lujo.

## Decisión

Aplicar **event sourcing**: la fuente de verdad es un **log append-only** de eventos de
dominio (`AccountOpened`, `MoneyDeposited`, `MoneyWithdrawn`). El estado actual se
**reconstruye por replay** (`Account.rebuild`). Cada comando reproduce el estado, valida la
regla y **agrega** un nuevo evento; nunca se hace update/delete. El log permite auditoría
total y "viajar en el tiempo" a cualquier versión.

Se usan `sealed interface` + `record` (Java 21) para modelar los eventos y un `switch`
exhaustivo con pattern matching para aplicarlos.

## Alternativas consideradas

1. **CRUD / estado mutable** — simple, pero pierde la historia; descartado para este dominio.
2. **Tabla de auditoría en paralelo** — guarda historia sin ser la fuente de verdad; puede
   divergir del estado real.
3. **CDC** — deriva cambios desde una base tradicional; no da el mismo control semántico que
   modelar eventos de dominio explícitos.

## Consecuencias

**Positivas**
- Auditoría inmutable y completa; reconstrucción de estados pasados (time-travel).
- Fuente natural de eventos para CQRS e integraciones.
- Escritura simple: solo append.

**Negativas / riesgos**
- Complejidad conceptual y cambio de mentalidad.
- **Versionado de eventos** a medida que evoluciona el esquema.
- Replay costoso con muchos eventos → mitigar con **snapshots**.
- Consultas ad-hoc requieren proyecciones (no se consulta el log directamente).

## Cumplimiento

- El `EventStore` solo expone `append` / `load` / `loadUpTo`: no permite modificar eventos.
- El estado del aggregate no se persiste; siempre se deriva por replay.
- La demo es en memoria; en producción sería un event store real con control de concurrencia
  optimista por (aggregate_id, sequence) y snapshots para acotar el replay.
