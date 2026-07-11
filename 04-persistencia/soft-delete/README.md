<!-- banner-badges -->
<p align="center">
  <a href="https://www.linkedin.com/in/soriamaximilianorodrigo/" target="_blank" rel="noopener noreferrer">
    <img width="100%" src="../../docs/img/banner.gif" alt="Maximiliano Rodrigo Soria">
  </a>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Spring_Boot-3.3.5-06C69C?style=flat-square&logo=springboot&logoColor=white&labelColor=1A1C1F" alt="Spring Boot">
  <img src="https://img.shields.io/badge/Java-21-06C69C?style=flat-square&logo=openjdk&logoColor=white&labelColor=1A1C1F" alt="Java 21">
  <img src="https://img.shields.io/badge/Docker-Compose-06C69C?style=flat-square&logo=docker&logoColor=white&labelColor=1A1C1F" alt="Docker">
  <img src="https://img.shields.io/badge/Patterns_Lab-04%C2%B7Persistencia-02ECB6?style=flat-square&labelColor=1A1C1F" alt="Categoría">
  <img src="https://img.shields.io/badge/Postman-Collection-06C69C?style=flat-square&logo=postman&logoColor=white&labelColor=1A1C1F" alt="Postman">
  <img src="https://img.shields.io/badge/Deck-8_páginas-06C69C?style=flat-square&logo=microsoftpowerpoint&logoColor=white&labelColor=1A1C1F" alt="Deck">
</p>

# Borrado Lógico (Soft Delete) — `@SQLDelete` + `@SQLRestriction`

> Módulo del *Software Architecture Lab*. Demuestra **un único concepto**: cómo "borrar" un
> registro **sin eliminarlo** físicamente — se marca `deleted = true`, desaparece de las
> consultas normales pero sigue vivo en la tabla para auditoría o recuperación.

**Categoría:** persistencia
**Stack:** Spring Boot 3 · Spring Data JPA · Hibernate · H2 (embebido) · Java 21 · Docker Compose
**Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)

---

## Conceptos clave

| Término | Significado |
|---|---|
| **Soft delete** | "Borrar" = marcar un flag; la fila permanece en la tabla. |
| **`@SQLDelete`** | Reemplaza el `DELETE` físico por un `UPDATE ... SET deleted = true`. |
| **`@SQLRestriction`** | Agrega `deleted = false` a toda consulta de la entidad (oculta los borrados). |
| **Purga / archivado** | Proceso que elimina o mueve definitivamente los borrados viejos. |

---

## 1. ¿Qué problema resuelve?

Un `DELETE` físico **destruye** la fila: se pierde la historia, se rompen referencias y no hay
vuelta atrás. En muchos dominios "borrar" debe ser **reversible y auditable** (una papelera, un
registro histórico, integridad referencial). El borrado lógico lo resuelve: en vez de eliminar,
marca `deleted = true`. Con `@SQLDelete` el `DELETE` se transforma en `UPDATE`, y con
`@SQLRestriction` Hibernate **oculta** los borrados de todas las consultas — sin reescribir cada
query. La fila sigue en la tabla y puede recuperarse o auditarse.

## 2. ¿Cuándo utilizarlo?

- Cuando "borrar" debe ser **reversible** (papelera, deshacer, recuperación de cuenta).
- Para conservar **historia y auditoría** (quién existió, reportes retroactivos).
- Cuando hay **referencias** a la fila que no deben quedar colgadas (integridad).
- Requisitos **legales/regulatorios** de retención de datos.

## 3. ¿Cuándo NO utilizarlo?

- Cuando la ley exige **borrado real** (p. ej. "derecho al olvido" del GDPR).
- Datos de **altísimo volumen** donde retener infla la tabla sin valor (usá purga/TTL).
- Si nunca vas a recuperar ni auditar: un `DELETE` físico es más simple.
- Cuando las **restricciones únicas** chocan con filas borradas y no querés complicarlas.

## 4. ¿Qué alternativas existen?

- **DELETE físico**: simple pero irreversible; pierde historia.
- **Tabla de archivado**: mover la fila a `products_deleted` (más control, más complejidad).
- **Versionado / event sourcing**: guardar el historial completo de cambios (otro trade-off).
- **Hibernate `@SoftDelete`** (6.4+): variante declarativa equivalente, más nueva.

## 5. ¿Cómo funciona internamente?

```
DELETE /products/2
   └─ @SQLDelete  →  UPDATE products SET deleted = true WHERE id = 2   (la fila NO se borra)

GET /products                       → Hibernate agrega @SQLRestriction → WHERE deleted = false
   └─ no incluye el producto 2

GET /products/all-including-deleted → SQL NATIVO (saltea el filtro de Hibernate)
   └─ muestra el producto 2 con deleted = true  ← sigue vivo en la tabla
```

La entidad [`Product`](./backend/src/main/java/com/ar/laboratory/softdelete/Product.java) lleva
`@SQLDelete` y `@SQLRestriction`. El
[`ProductRepository`](./backend/src/main/java/com/ar/laboratory/softdelete/ProductRepository.java)
expone `findAllIncludingDeleted()` con **query nativa** para demostrar que la fila persiste.
Diagrama en [`documentacion/Diagrama.mmd`](./documentacion/Diagrama.mmd).

## 6. Implementación paso a paso

1. **Bandera:** agregar `boolean deleted = false` a la entidad `Product`.
2. **`@SQLDelete`:** `UPDATE products SET deleted = true WHERE id = ?` (borrado → update).
3. **`@SQLRestriction`:** `"deleted = false"` para ocultar los borrados en toda consulta JPA.
4. **Servicio/endpoint:** `DELETE /products/{id}` llama `deleteById` (dispara el `@SQLDelete`).
5. **Prueba visible:** `GET /products/all-including-deleted` con SQL nativo muestra la fila viva.

## 7. Ejecución local con Docker Compose

```bash
cd patterns-lab/04-persistencia/soft-delete
docker compose up --build      # API en :8080 (H2 embebido)

# 1) listar productos activos
curl localhost:8080/products
#   -> [{"id":1,...},{"id":2,...},{"id":3,...}]

# 2) borrar (lógico) el producto 2
curl -X DELETE localhost:8080/products/2      # 204 No Content

# 3) ya no aparece en la lista normal (@SQLRestriction lo oculta)
curl localhost:8080/products
#   -> [{"id":1,...},{"id":3,...}]

# 4) pero la fila sigue viva (SQL nativo): deleted=true
curl localhost:8080/products/all-including-deleted
#   -> [...,{"id":2,"name":"Mouse inalámbrico","priceCents":25000,"deleted":true}]
```

## 8. Ventajas y desventajas

**Ventajas**
- Borrado reversible (papelera) y auditable: la historia se conserva.
- Transparente: `@SQLRestriction` filtra sin tocar las consultas existentes.
- No rompe referencias: las FKs siguen apuntando a una fila que existe.

**Desventajas**
- La tabla **crece**: hay que archivar/purgar periódicamente.
- Las **restricciones únicas** deben contemplar `deleted` (índice parcial o columna extra).
- **SQL nativo** y algunos `JOIN` no aplican el filtro: hay que recordarlo a mano.

## 9. Trade-offs

Se **gana** reversibilidad, auditoría e integridad referencial a cambio de **resignar**
simplicidad de esquema (una bandera y sus índices), crecimiento de tablas (purga) y el cuidado
con unicidad y queries nativas. Frente a una **tabla de archivado**, el soft delete es menos
intrusivo pero mezcla vivos y borrados en la misma tabla. Regla práctica: **soft delete cuando el
borrado deba deshacerse o auditarse**; físico cuando la ley o el volumen lo exijan.

## 10. Referencias

- Hibernate ORM — *@SQLDelete / @SQLRestriction*: https://docs.jboss.org/hibernate/orm/current/userguide/html_single/Hibernate_User_Guide.html#dynamic-filtering
- Hibernate ORM — *@SoftDelete* (6.4+): https://docs.jboss.org/hibernate/orm/current/userguide/html_single/Hibernate_User_Guide.html#soft-delete
- Spring Data JPA — *Reference*: https://docs.spring.io/spring-data/jpa/reference/
- Martin Fowler — *Soft Delete* (bliki / patrones de datos): https://www.martinfowler.com/bliki/

---

## Estructura de esta carpeta

```text
soft-delete/
├── README.md
├── docker-compose.yml
├── backend/
│   ├── build.gradle · Dockerfile · settings.gradle
│   └── src/main/java/com/ar/laboratory/softdelete/
│       ├── SoftDeleteApplication.java
│       ├── Product.java              # @SQLDelete + @SQLRestriction + flag deleted
│       ├── ProductRepository.java    # findAllIncludingDeleted() con SQL nativo
│       ├── ProductService.java       # deleteById dispara el borrado lógico
│       ├── ProductController.java    # GET / DELETE / all-including-deleted
│       └── DataSeeder.java           # precarga productos de ejemplo
├── documentacion/  # SOFT-DELETE.pptx · SOFT-DELETE.pdf · ADR.md · Diagrama.mmd
└── extras/postman_collection.json
```


---

<!-- diagrama-mermaid -->
## 📊 Diagrama

```mermaid
%% Soft delete: @SQLDelete convierte el DELETE en UPDATE deleted=true; @SQLRestriction lo oculta
%% Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256
%% LinkedIn: https://www.linkedin.com/in/soriamaximilianorodrigo/
flowchart TB
    DEL[DELETE /products/2] -->|@SQLDelete| UPD[UPDATE products SET deleted=true WHERE id=2]
    UPD --> DB[(products: la fila sigue viva)]
    Q1[GET /products] -->|@SQLRestriction deleted=false| DB
    DB -->|solo activos| R1[No incluye el 2]
    Q2[GET /products/all-including-deleted] -->|SQL nativo sin filtro| DB
    DB -->|todas las filas| R2[Muestra el 2 con deleted=true]
    classDef c fill:#0F2A3F,stroke:#14B8A6,color:#fff;
    class DB,UPD c;
```


---

<!-- deck-preview -->
## 🎞️ Presentación

<p align="center">
  <a href="documentacion/SOFT-DELETE.pdf">
    <img width="70%" src="documentacion/imagenes/deck-preview.png" alt="Deck (primera slide)">
  </a>
</p>

> Deck completo (8 páginas) en [`SOFT-DELETE.pdf`](documentacion/SOFT-DELETE.pdf).
