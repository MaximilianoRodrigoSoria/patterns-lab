# Contribuir

¡Gracias por tu interés en el **Software Architecture Lab**! Es un proyecto didáctico: cada módulo demuestra **un solo** patrón, técnica o paradigma, de forma autocontenida y ejecutable.

## Principios

- **Un concepto por módulo.** Si un ejemplo necesita otro patrón, se referencia, no se reimplementa.
- **Ejecutable siempre.** `docker compose up` debe levantar el módulo sin pasos manuales extra.
- **Documentado.** Cada módulo responde las **10 preguntas** fijas en su README, y trae ADR, diagrama Mermaid y colección Postman.

## Estructura de un módulo

```
<categoria>/<modulo>/
├── backend/            # Spring Boot 3.3.5 · Java 21 · Gradle
├── docker-compose.yml  # docker compose up → http://localhost:8080
├── README.md           # 10 preguntas + diagrama
├── documentacion/      # ADR.md · Diagrama.mmd · deck .pptx/.pdf
└── extras/             # postman_collection.json
```

## Flujo de contribución

1. Hacé un fork y creá una rama: `git checkout -b feature/mi-modulo`.
2. Seguí la estructura y las convenciones (paquete `com.ar.laboratory`, español en docs).
3. Verificá que el módulo compila y levanta con Docker.
4. Commit con [Conventional Commits](https://www.conventionalcommits.org/): `feat: ...`, `fix: ...`, `docs: ...`.
5. Abrí un Pull Request describiendo qué patrón agrega o corrige.

## Estilo

- Código y comentarios en inglés donde sea idiomático; explicaciones y docs en español.
- Un ADR por módulo con la decisión central.
- Diagramas en Mermaid (`.mmd`), versionables.
