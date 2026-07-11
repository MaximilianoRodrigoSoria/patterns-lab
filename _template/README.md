# <Nombre del patrón>

> Plantilla de módulo. Copiar esta carpeta a `<categoria>/<patron>/`, renombrar y
> completar. Todo módulo del lab responde **las mismas 10 preguntas** y respeta la
> misma estructura, para que sean comparables entre sí.

**Categoría:** <arquitectura | resiliencia | integración | persistencia | observabilidad | seguridad>
**Stack:** Spring Boot · React · Docker Compose · <DB/mensajería/observabilidad según aplique>

---

## 1. ¿Qué problema resuelve?
<Descripción breve del problema concreto que ataca el patrón.>

## 2. ¿Cuándo utilizarlo?
<Contextos y señales donde conviene.>

## 3. ¿Cuándo NO utilizarlo?
<Anti-casos: cuándo agrega complejidad sin beneficio.>

## 4. ¿Qué alternativas existen?
<Patrones o enfoques que compiten o complementan.>

## 5. ¿Cómo funciona internamente?
<Mecánica del patrón. Incluir diagrama Mermaid en `documentacion/Diagrama.mmd`.>

## 6. Implementación paso a paso
<Guía reproducible: componentes, orden de construcción, puntos clave del código.>

## 7. Ejecución local con Docker Compose
```bash
docker compose up
# endpoints / paneles y puertos:
# - ...
```

## 8. Ventajas y desventajas
**Ventajas:** <...>
**Desventajas:** <...>

## 9. Trade-offs
<Qué se gana y qué se resigna al adoptar el patrón.>

## 10. Referencias
<Enlaces a documentación oficial, artículos y libros.>

---

## Estructura de esta carpeta

```text
<patron>/
├── README.md                 # este archivo
├── backend/                  # Spring Boot
├── frontend/                 # React (si aplica)
├── docker-compose.yml        # levanta el ejemplo completo
├── documentacion/
│   ├── <Patron>.pdf
│   ├── <Patron>.pptx
│   ├── ADR.md
│   ├── Diagrama.mmd
│   └── imagenes/
└── extras/
    └── postman_collection.json
```
