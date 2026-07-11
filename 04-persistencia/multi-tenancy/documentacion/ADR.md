# ADR-001 — Multi-tenancy por columna discriminadora (tenant_id)

- **Estado:** Aceptado
- **Fecha:** 2026-07-07
- **Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)
- **Contexto del módulo:** `patterns-lab/04-persistencia/multi-tenancy`

## Contexto del módulo

Un SaaS atiende a varios clientes (tenants) que comparten la aplicación. Los datos de un tenant
no deben ser visibles para otro, pero mantener una base por cliente sería costoso de operar.

## Contexto

Necesitamos aislar los datos por tenant con bajo costo operativo y sin multiplicar infraestructura,
resolviendo el tenant en cada request de forma transparente para la lógica de negocio.

## Decisión

Usar **multi-tenancy por columna discriminadora**: una sola base y tabla compartida, cada fila con
`tenant_id`. Un `TenantContext` (ThreadLocal) se puebla desde el header `X-Tenant-ID` mediante un
filtro, y todas las consultas filtran por ese tenant (`findByTenantId`). Es la estrategia más
barata de operar de las tres clásicas.

## Alternativas consideradas

1. **Base por tenant** (*database per tenant*) — máximo aislamiento; costo y operación altos.
2. **Schema por tenant** — aislamiento intermedio; complejidad de migraciones por schema.
3. **Columna discriminadora** (elegida) — más barata y simple; el aislamiento es **lógico**
   (depende del filtro), no físico.

## Consecuencias

**Positivas**
- Una sola base/tabla: mínimo costo e infra; onboarding de tenants trivial.
- Migraciones y despliegues únicos para todos los tenants.

**Negativas / riesgos**
- El aislamiento es **lógico**: un filtro olvidado filtra datos entre tenants (riesgo serio).
- Sin límites físicos: un tenant "ruidoso" puede afectar a otros (noisy neighbor).
- Índices y consultas deben incluir `tenant_id` para rendir bien.

## Cumplimiento

- Toda lectura/escritura pasa por el `TenantContext` (nunca se consulta sin tenant).
- El `TenantFilter` limpia el ThreadLocal por request (sin fugas entre requests).
- Las claves e índices incluyen `tenant_id`; las lecturas por id usan `findByIdAndTenantId`.
