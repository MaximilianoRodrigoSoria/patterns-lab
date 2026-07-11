# ADR-001 — Auditoría automática con JPA Auditing (@CreatedBy / @LastModifiedBy)

- **Estado:** Aceptado
- **Fecha:** 2026-07-07
- **Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)
- **Contexto del módulo:** `patterns-lab/04-persistencia/auditoria`

## Contexto del módulo

Cada documento debe registrar **cuándo** fue creado/modificado y **quién** lo hizo, para
trazabilidad y cumplimiento. Poner esa lógica a mano en cada servicio es repetitivo y frágil.

## Contexto

Queremos que los campos de auditoría se llenen **solos** al persistir/actualizar, sin ensuciar la
lógica de negocio ni depender de que cada endpoint se acuerde de setearlos.

## Decisión

Usar **JPA Auditing** de Spring Data. `@EnableJpaAuditing` + `AuditingEntityListener` completan
`@CreatedDate`/`@LastModifiedDate` (fecha) y `@CreatedBy`/`@LastModifiedBy` (usuario). El "quién"
lo aporta un `AuditorAware<String>` que lee el usuario del `UserContext` (ThreadLocal poblado por
un filtro desde el header `X-User`); si no hay usuario, cae a `"system"`.

## Alternativas consideradas

1. **Setear a mano** en cada servicio — repetitivo y fácil de olvidar.
2. **Triggers de base de datos** — llenan fecha/usuario en la DB; opacos para la app y acoplados al motor.
3. **Hibernate Envers** — auditoría de historial completo (tabla `_AUD`); más potente pero más pesado.
4. **AOP propio** (`@Aspect` alrededor de los `save`) — reinventa lo que ya da JPA Auditing.

## Consecuencias

**Positivas**
- Los campos se llenan automáticamente; la lógica de negocio queda limpia.
- Declarativo y estándar de Spring Data; fácil de aplicar a más entidades.

**Negativas / riesgos**
- El `AuditorAware` depende del contexto: hay que poblar (y limpiar) el ThreadLocal por request.
- En hilos async/batch hay que **propagar** el usuario manualmente.
- Registra el estado actual (quién/cuándo), no el **historial** completo (para eso, Envers).

## Cumplimiento

- Toda entidad auditada usa `@EntityListeners(AuditingEntityListener.class)`.
- El `UserContextFilter` limpia el ThreadLocal en el `finally` (sin fugas entre requests).
- El `AuditorAware` nunca devuelve vacío: default `"system"` para procesos sin usuario.
