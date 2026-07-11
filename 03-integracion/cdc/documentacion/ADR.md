# ADR-001 — Derivar eventos de cambio con CDC

- **Estado:** Aceptado
- **Fecha:** 2026-07-06
- **Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)
- **Contexto del módulo:** `patterns-lab/03-integracion/cdc`

## Contexto

Otros sistemas necesitan enterarse de cada cambio de datos, sin modificar la app para que
publique eventos y sin polling que pierde cambios intermedios.

## Decisión

Usar **Change Data Capture**: leer el **log de transacciones** de la base (WAL/binlog) y derivar
un flujo de eventos de cambio (op, tabla, pk, after) con LSN creciente. La demo simula el log;
en producción, Debezium.

## Alternativas consideradas

1. **Publicar eventos desde la app** — más semántico, más acoplado; complementario.
2. **Polling por timestamp/versión** — simple pero pierde intermedios y castiga la base.
3. **Triggers a tabla de auditoría** — invasivo, con overhead.

## Consecuencias

**Positivas**
- Captura completa, bajo impacto, no invasivo (con Debezium).

**Negativas / riesgos**
- Acopla al esquema/log físico; manejar cambios de esquema; infra adicional.

## Cumplimiento

- Cada operación deja un evento con LSN creciente.
- Los eventos reflejan filas; para conceptos de dominio, se combina con eventos/Outbox.
- En producción, Debezium lee el log sin tocar la app.
