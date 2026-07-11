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
  <img src="https://img.shields.io/badge/Patterns_Lab-02%C2%B7Resiliencia-02ECB6?style=flat-square&labelColor=1A1C1F" alt="Categoría">
  <img src="https://img.shields.io/badge/Postman-Collection-06C69C?style=flat-square&logo=postman&logoColor=white&labelColor=1A1C1F" alt="Postman">
  <img src="https://img.shields.io/badge/Deck-8_páginas-06C69C?style=flat-square&logo=microsoftpowerpoint&logoColor=white&labelColor=1A1C1F" alt="Deck">
</p>

# Idempotencia — reintentar sin duplicar efectos

> Módulo del *Software Architecture Lab*. Demuestra **un único concepto**: usar una
> **Idempotency-Key** para que reintentar una operación mutante (un pago) **no** la ejecute dos
> veces — el servidor reconoce la clave y devuelve el mismo resultado.

**Categoría:** resiliencia
**Stack:** Spring Boot 3 · Java 21 · Docker Compose
**Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)

> **Relación con [`retry`](../retry) y [`outbox-pattern`](../../01-arquitectura/outbox-pattern):**
> los reintentos (retry) y las entregas at-least-once (outbox) **requieren** idempotencia para
> ser seguros. Es la base que hace que "reintentar" no signifique "duplicar".

---

## Conceptos clave

| Término | Significado |
|---|---|
| **Idempotente** | Ejecutar la operación 1 o N veces da el mismo efecto. |
| **Idempotency-Key** | Clave única por intención que el cliente envía en un header. |
| **Deduplicación** | Reconocer una clave ya vista y no re-ejecutar. |
| **At-least-once** | Entrega que puede repetir; la idempotencia la hace segura. |

---

## 1. ¿Qué problema resuelve?

En sistemas distribuidos los mensajes y requests **se repiten**: un timeout hace que el cliente
reintente, un relay entrega dos veces, el usuario toca "pagar" dos veces. Si la operación muta
estado (cobrar, crear un pedido), repetirla **duplica el efecto** (doble cobro). La idempotencia
lo evita: el cliente adjunta una **clave única por intención**; si el servidor ya la procesó,
devuelve el **mismo** resultado sin volver a ejecutar. Así, reintentar es seguro.

## 2. ¿Cuándo utilizarlo?

- Operaciones **mutantes** que pueden reintentarse (pagos, crear pedido, transferencias).
- APIs públicas donde el cliente **reintenta** ante timeouts.
- Consumidores de mensajería **at-least-once** (Kafka, colas, outbox).
- Webhooks entrantes que el proveedor puede reenviar.

## 3. ¿Cuándo NO utilizarlo?

- Operaciones ya **naturalmente idempotentes** (un `PUT` que setea el mismo valor, un `GET`).
- Lecturas sin efectos.
- Cuando el costo de guardar/expirar claves no se justifica (bajísimo volumen, sin reintentos).

## 4. ¿Qué alternativas existen?

- **Operaciones naturalmente idempotentes** (diseñar el `PUT`/upsert idempotente).
- **Deduplicación por id de mensaje** en el consumidor.
- **Unique constraint** en la base (rechaza el duplicado a nivel datos).
- **Tokens de un solo uso** emitidos por el servidor antes de la operación.

## 5. ¿Cómo funciona internamente?

```
POST /pay  (Idempotency-Key: abc-123)
   ├─ ¿la clave ya existe?  no → ejecuta (cobra), guarda key→resultado, replayed=false
   └─                        sí → devuelve el resultado guardado, replayed=true (no cobra)
```

El [`PaymentService`](./backend/src/main/java/com/ar/laboratory/idempotencia/PaymentService.java)
usa `computeIfAbsent` (chequear-y-crear atómico) sobre la clave. Diagrama en
[`documentacion/Diagrama.mmd`](./documentacion/Diagrama.mmd).

## 6. Implementación paso a paso

1. El cliente genera una **clave única por intención** y la manda en `Idempotency-Key`.
2. El servidor busca la clave en un store (tabla/Redis con TTL y unicidad).
3. Si **no** existe: ejecuta, guarda `clave → resultado` de forma atómica, responde.
4. Si **existe**: devuelve el resultado guardado (sin re-ejecutar).
5. Manejar concurrencia (dos requests simultáneos con la misma clave) con un lock/constraint.

## 7. Ejecución local con Docker Compose

```bash
cd patterns-lab/02-resiliencia/idempotencia
docker compose up --build      # API en :8080

curl -X POST "localhost:8080/pay?amount=1500" -H "Idempotency-Key: abc-123"   # replayed:false
curl -X POST "localhost:8080/pay?amount=1500" -H "Idempotency-Key: abc-123"   # mismo paymentId, replayed:true
curl -X POST "localhost:8080/pay?amount=1500" -H "Idempotency-Key: otra-999"  # nuevo paymentId
```

## 8. Ventajas y desventajas

**Ventajas**
- Reintentos y entregas at-least-once **seguros** (sin duplicar).
- Evita el doble cobro y los efectos repetidos.
- Estándar en APIs serias (Stripe, PayPal usan Idempotency-Key).

**Desventajas**
- Hay que **almacenar** las claves y expirarlas (store + TTL).
- Manejar la **concurrencia** de requests con la misma clave.
- El cliente debe **generar y reusar** bien la clave.

## 9. Trade-offs

Se **gana** seguridad para reintentar operaciones mutantes, base de toda entrega confiable. Se
**resigna** algo de complejidad: un store de claves con expiración y el manejo de la
concurrencia. Es un requisito casi obligatorio en pagos y mensajería at-least-once.

## 10. Referencias

- Stripe — *Idempotent requests*: https://docs.stripe.com/api/idempotent_requests
- IETF — *The Idempotency-Key HTTP Header Field* (draft).
- Microsoft — *Idempotency* (Azure Architecture Center).
- AWS — *Making retries safe with idempotency*.

---

## Estructura de esta carpeta

```text
idempotencia/
├── README.md · docker-compose.yml
├── backend/src/main/java/com/ar/laboratory/idempotencia/
│   ├── IdempotenciaApplication.java
│   ├── PaymentService.java      # store clave→resultado (computeIfAbsent)
│   ├── PaymentController.java   # POST /pay + header Idempotency-Key
│   └── ApiExceptionHandler.java
├── documentacion/  # IDEMPOTENCIA.pptx · ADR.md · Diagrama.mmd
└── extras/postman_collection.json
```


---

<!-- diagrama-mermaid -->
## 📊 Diagrama

```mermaid
%% Idempotencia: misma Idempotency-Key -> mismo resultado, sin re-ejecutar
%% Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256
%% LinkedIn: https://www.linkedin.com/in/soriamaximilianorodrigo/
flowchart TD
    A[POST /pay + Idempotency-Key] --> B{la clave ya existe?}
    B -->|no| C[ejecuta cobro] --> D[guarda key -> resultado] --> E[responde replayed=false]
    B -->|si| F[devuelve resultado guardado replayed=true - NO cobra]
    classDef ok fill:#E6F5F1,stroke:#0D9488,color:#0F2A3F;
    classDef rep fill:#FFF7ED,stroke:#F59E0B,color:#7C4A03;
    class E ok;
    class F rep;
```


---

<!-- deck-preview -->
## 🎞️ Presentación

<p align="center">
  <a href="documentacion/IDEMPOTENCIA.pdf">
    <img width="70%" src="documentacion/imagenes/deck-preview.png" alt="Deck (primera slide)">
  </a>
</p>

> Deck completo (8 páginas) en [`IDEMPOTENCIA.pdf`](documentacion/IDEMPOTENCIA.pdf).
