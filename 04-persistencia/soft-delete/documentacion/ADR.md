# ADR-001 — Borrado lógico con Hibernate @SQLDelete + @SQLRestriction

- **Estado:** Aceptado
- **Fecha:** 2026-07-07
- **Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)
- **Contexto del módulo:** `patterns-lab/04-persistencia/soft-delete`

## Contexto del módulo

Al "borrar" un producto no queremos perder el registro: hace falta para auditoría, reportes
históricos, integridad referencial y una eventual recuperación (papelera).

## Contexto

Un `DELETE` físico elimina la fila y rompe referencias e historia. Necesitamos que el borrado
sea reversible y auditable, ocultando el registro de las consultas normales sin reescribirlas.

## Decisión

Usar **borrado lógico**: la entidad `Product` lleva una bandera `deleted`. Con
`@SQLDelete(sql = "UPDATE products SET deleted = true WHERE id = ?")` el `DELETE` se convierte en
un `UPDATE`, y con `@SQLRestriction("deleted = false")` Hibernate agrega ese filtro a toda
consulta de la entidad. Un endpoint con **SQL nativo** demuestra que la fila sigue viva.

## Alternativas consideradas

1. **DELETE físico** — simple, pero pierde historia e integridad; irreversible.
2. **Filtro manual en cada query** (`where deleted = false`) — fácil de olvidar; frágil.
3. **Tabla de archivado** (mover la fila a `products_deleted`) — más complejo y con duplicación.
4. **Hibernate `@SoftDelete` (6.4+)** — más declarativo; se optó por `@SQLDelete/@SQLRestriction`
   por control explícito y compatibilidad amplia.

## Consecuencias

**Positivas**
- Borrado reversible y auditable; se conserva la historia.
- El filtro es transparente: las consultas existentes no cambian.

**Negativas / riesgos**
- Las tablas **crecen** (hay que archivar/purgar periódicamente).
- Las **restricciones únicas** deben contemplar `deleted` (o un índice parcial).
- Las queries nativas y los `JOIN` deben recordar el filtro (no lo aplica Hibernate).

## Cumplimiento

- La bandera `deleted` nunca se expone en la API ni se setea a mano fuera del patrón.
- Toda consulta JPA de la entidad hereda `@SQLRestriction`.
- Las FKs y restricciones únicas consideran el borrado lógico.
