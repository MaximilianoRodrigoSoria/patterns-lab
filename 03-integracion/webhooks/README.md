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
  <img src="https://img.shields.io/badge/Patterns_Lab-03%C2%B7Integración-02ECB6?style=flat-square&labelColor=1A1C1F" alt="Categoría">
  <img src="https://img.shields.io/badge/Postman-Collection-06C69C?style=flat-square&logo=postman&logoColor=white&labelColor=1A1C1F" alt="Postman">
  <img src="https://img.shields.io/badge/Deck-8_páginas-06C69C?style=flat-square&logo=microsoftpowerpoint&logoColor=white&labelColor=1A1C1F" alt="Deck">
</p>

# Webhooks — que el evento te busque a vos

> Módulo del *Software Architecture Lab*. Demuestra **un único concepto**: notificar a otro
> sistema con una **llamada HTTP saliente** cuando ocurre un evento (en vez de que ese sistema
> haga *polling*), **firmando** el payload con HMAC para que el receptor pueda verificar
> autenticidad e integridad.

**Categoría:** integración
**Stack:** Spring Boot 3 · Java 21 · HMAC-SHA256 · Docker Compose
**Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)

---

## Conceptos clave

| Término | Significado |
|---|---|
| **Webhook** | Callback HTTP que el proveedor invoca en tu endpoint al ocurrir un evento. |
| **HMAC** | Firma con secreto compartido para probar autenticidad e integridad del payload. |
| **Reintentos** | El emisor reintenta si el receptor no responde 2xx. |
| **Idempotencia** | El receptor deduplica por id (los reintentos pueden repetir el evento). |

---

## 1. ¿Qué problema resuelve?

Cuando un sistema externo (una pasarela de pago, GitHub, un CRM) necesita avisarte de un evento,
la opción ingenua es que **vos** le preguntes cada tanto (*polling*): ineficiente y con retraso.
Los **webhooks** invierten el control: el proveedor te hace una **llamada HTTP** apenas ocurre el
evento. Como cualquiera podría postear a tu endpoint, se **firma** el payload con un secreto
compartido (HMAC): el receptor recomputa la firma y así confirma que viene de quien dice y que
no fue alterado.

## 2. ¿Cuándo utilizarlo?

- Recibir eventos de **terceros** (pagos, git, mensajería, e-commerce).
- Notificar a **tus** clientes/integraciones cuando pasa algo en tu sistema.
- Integraciones **event-driven** entre organizaciones (cross-boundary).
- Cuando el polling es demasiado lento o costoso.

## 3. ¿Cuándo NO utilizarlo?

- Comunicación **interna** de alto volumen (mejor Kafka/colas).
- Cuando necesitás **respuesta** con datos (webhook es *fire-and-forget*, no request/response).
- Si el receptor no puede exponer un endpoint público/seguro.

## 4. ¿Qué alternativas existen?

- **Polling** de una API (simple, con retraso y costo).
- **WebSockets / SSE** para streams en tiempo real hacia el cliente.
- **Colas/streaming** (Kafka, SQS) para integración interna.
- **WebSub / PubSubHubbub** para pub/sub sobre HTTP.

## 5. ¿Cómo funciona internamente?

```
EMISOR: arma payload → firma = HMAC-SHA256(payload, secreto) → POST al endpoint del cliente
        headers: X-Signature: sha256=...

RECEPTOR: recomputa HMAC(payload, secreto)
          ¿coincide con X-Signature? → 200 aceptado    (comparación en tiempo constante)
                                     → 401 rechazado
```

El [`WebhookController`](./backend/src/main/java/com/ar/laboratory/webhooks/WebhookController.java)
tiene emisor y receptor; el [`HmacSigner`](./backend/src/main/java/com/ar/laboratory/webhooks/HmacSigner.java)
firma y verifica. Diagrama en [`documentacion/Diagrama.mmd`](./documentacion/Diagrama.mmd).

## 6. Implementación paso a paso

1. **Emisor**: al ocurrir el evento, serializa el payload y calcula `HMAC-SHA256(payload, secreto)`.
2. Envía un **POST** al endpoint del cliente con el header `X-Signature`.
3. **Receptor**: recomputa la firma y la compara en **tiempo constante**.
4. Responder 2xx si es válida; el emisor **reintenta** si no.
5. El receptor **deduplica** por id (los reintentos repiten) y valida timestamp (anti-replay).

## 7. Ejecución local con Docker Compose

```bash
cd patterns-lab/03-integracion/webhooks
docker compose up --build      # API en :8080

curl -X POST "localhost:8080/emit?event=order.paid"   # firma y entrega (delivered: 200)
curl localhost:8080/received                           # el receptor lo aceptó
# firma inválida -> 401
curl -i -X POST localhost:8080/receiver -H "X-Signature: sha256=falsa" \
     -H "Content-Type: application/json" -d '{"event":"x"}'
```

## 8. Ventajas y desventajas

**Ventajas**
- Tiempo real sin polling; el proveedor te avisa al instante.
- Simple sobre HTTP; interoperable entre organizaciones.
- La firma HMAC da autenticidad e integridad con poco costo.

**Desventajas**
- El receptor debe exponer un **endpoint público** y protegerlo.
- Entrega **at-least-once** con reintentos → idempotencia necesaria.
- Manejo de fallos, backoff, colas de reintento y anti-replay a cargo tuyo.

## 9. Trade-offs

Se **gana** notificación inmediata y desacople entre organizaciones con un simple POST. Se
**resigna** garantía de entrega perfecta (hay reintentos → duplicados) y se asume la seguridad
del endpoint (firma, timestamp, allow-list de IPs). Para integración **interna** de alto volumen,
conviene un broker; los webhooks brillan en el borde, entre sistemas de terceros.

## 10. Referencias

- Stripe — *Webhooks*: https://docs.stripe.com/webhooks
- GitHub — *Securing your webhooks* (HMAC): https://docs.github.com/webhooks/using-webhooks/validating-webhook-deliveries
- *webhooks.fyi* — buenas prácticas: https://webhooks.fyi/
- OWASP — *Server-Side Request Forgery* (cuidados al recibir).

---

## Estructura de esta carpeta

```text
webhooks/
├── README.md · docker-compose.yml
├── backend/src/main/java/com/ar/laboratory/webhooks/
│   ├── WebhooksApplication.java
│   ├── HmacSigner.java        # firma/verifica HMAC-SHA256 (tiempo constante)
│   └── WebhookController.java # /emit (firma+entrega), /receiver (verifica), /received
├── documentacion/  # WEBHOOKS.pptx · ADR.md · Diagrama.mmd
└── extras/postman_collection.json
```


---

<!-- diagrama-mermaid -->
## 📊 Diagrama

```mermaid
%% Webhooks: emisor firma con HMAC, receptor verifica
%% Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256
%% LinkedIn: https://www.linkedin.com/in/soriamaximilianorodrigo/
sequenceDiagram
    autonumber
    participant E as Emisor (proveedor)
    participant R as Receptor (tu endpoint)

    Note over E: ocurre un evento (order.paid)
    Note over E: firma = HMAC-SHA256(payload, secreto)
    E->>R: POST /receiver + X-Signature + payload
    Note over R: recomputa HMAC(payload, secreto)
    alt firma coincide
        R-->>E: 200 aceptado
    else firma inválida / ausente
        R-->>E: 401 rechazado
    end
    Note over E: si no hay 2xx, reintenta (backoff) → receptor idempotente
```


---

<!-- deck-preview -->
## 🎞️ Presentación

<p align="center">
  <a href="documentacion/WEBHOOKS.pdf">
    <img width="70%" src="documentacion/imagenes/deck-preview.png" alt="Deck (primera slide)">
  </a>
</p>

> Deck completo (8 páginas) en [`WEBHOOKS.pdf`](documentacion/WEBHOOKS.pdf).
