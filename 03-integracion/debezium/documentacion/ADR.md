# ADR-001 — Implementar CDC con Debezium

- **Estado:** Aceptado
- **Fecha:** 2026-07-06
- **Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)
- **Contexto del módulo:** `patterns-lab/03-integracion/debezium`

## Contexto

Se necesita CDC en producción. Escribir el capturador a mano (leer WAL/binlog, snapshots,
offsets, reconexión, formato por motor) es complejo y frágil.

## Decisión

Usar **Debezium** sobre **Kafka Connect**: conectores por motor que leen el log, hacen snapshot
inicial y producen eventos con un **envelope** estándar (`op`, `before`, `after`, `source`) a
Kafka. Consumimos esos eventos; opcionalmente, el **Outbox Event Router** publica el outbox.

## Alternativas consideradas

1. **CDC casero** — más control, mucho más trabajo y riesgo; se cubre en el módulo `cdc`.
2. **Polling** — pierde cambios intermedios; castiga la base.
3. **Servicios gestionados** (DMS/Datastream) — menos operación, menos control/portabilidad.

## Consecuencias

**Positivas**
- CDC robusto y estándar sin reinventar; múltiples motores; integra con streaming.

**Negativas / riesgos**
- Requiere Kafka Connect y operar el conector; acople al esquema físico; config inicial.

## Cumplimiento

- El envelope Debezium (op c/u/d + before/after + source) es el contrato de eventos.
- Los cambios de esquema se gestionan (compatibilidad de eventos).
- Para eventos de dominio, se combina con Outbox (Event Router).
