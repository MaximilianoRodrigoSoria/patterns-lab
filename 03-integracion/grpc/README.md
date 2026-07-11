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

# gRPC — RPC contract-first, binario y con streaming

> Módulo del *Software Architecture Lab*. Demuestra **un único concepto**: comunicación entre
> servicios por **RPC tipado** definido en un `.proto` (contract-first), con mensajes binarios
> (Protocol Buffers) sobre HTTP/2 y soporte de **streaming**. Se contrasta con REST.

**Categoría:** integración
**Stack:** Spring Boot 3 · Java 21 · Protocol Buffers (contrato) · Docker Compose
**Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)

> **Demo conceptual:** para ser auto-contenida y sin el codegen de protobuf, el "stub" está
> escrito a mano y se expone por REST. El contrato real vive en
> [`backend/src/main/proto/order.proto`](./backend/src/main/proto/order.proto). En producción,
> `protoc` + grpc-java generan cliente y servidor, y se habla gRPC sobre HTTP/2.

---

## Conceptos clave

| Término | Significado |
|---|---|
| **gRPC** | Framework RPC de alto rendimiento (HTTP/2 + Protocol Buffers). |
| **.proto** | El contrato: servicios y mensajes, del que se generan los stubs. |
| **Protobuf** | Serialización binaria compacta y tipada. |
| **Streaming** | 4 modos: unary, server-streaming, client-streaming, bidireccional. |

---

## 1. ¿Qué problema resuelve?

Para comunicación **service-to-service** de baja latencia y alto volumen, REST/JSON puede ser
pesado (texto, sin contrato fuerte, sin streaming nativo). gRPC ofrece un **contrato tipado**
(`.proto`) del que se generan cliente y servidor, mensajes **binarios** compactos, multiplexado
sobre **HTTP/2** y **streaming** en ambas direcciones. Resultado: llamadas rápidas, fuertemente
tipadas y con evolución de esquema controlada.

## 2. ¿Cuándo utilizarlo?

- Comunicación **interna** entre microservicios (baja latencia, alto throughput).
- Cuando querés **contract-first** y stubs generados en varios lenguajes (polyglot).
- Casos de **streaming** (telemetría, chat, feeds) que REST no cubre bien.
- Redes internas donde podés usar **HTTP/2** de punta a punta.

## 3. ¿Cuándo NO utilizarlo?

- APIs **públicas** para navegadores (gRPC-Web tiene limitaciones; REST/JSON es más simple).
- Cuando la **legibilidad** y el tooling de REST/JSON pesan más que el rendimiento.
- Integraciones simples de bajo volumen donde REST alcanza y sobra.

## 4. ¿Qué alternativas existen?

- **REST/JSON** (universal, legible; ver el módulo `rest-vs-graphql`).
- **GraphQL** (el cliente elige los campos; otro trade-off).
- **Thrift**, **Avro RPC**, **Cap'n Proto** (RPC binarios).
- **Mensajería** (Kafka/RabbitMQ) para lo asíncrono.

## 5. ¿Cómo funciona internamente?

```
order.proto  ──(protoc + grpc-java)──►  stub cliente + stub servidor
Cliente ── GetOrder(GetOrderRequest) ──HTTP/2──► Servidor  (unary: 1→1)
Cliente ── ListOrders(req) ◄──stream de Order──  Servidor  (server-streaming: 1→N)
```

En la demo, [`OrderService`](./backend/src/main/java/com/ar/laboratory/grpc/OrderService.java)
implementa unary (`getOrder`) y server-streaming (`listOrders` emite por un observer). Diagrama en
[`documentacion/Diagrama.mmd`](./documentacion/Diagrama.mmd).

## 6. Implementación paso a paso

1. Definir el contrato en un **`.proto`** (servicios + mensajes).
2. Generar los **stubs** con `protoc` + grpc-java (cliente y servidor).
3. Implementar el servicio extendiendo el stub generado (`onNext`/`onCompleted` para streaming).
4. El cliente invoca métodos tipados como si fueran locales.
5. Exponer/consumir sobre **HTTP/2**; para navegadores, gRPC-Web + proxy.

## 7. Ejecución local con Docker Compose

```bash
cd patterns-lab/03-integracion/grpc
docker compose up --build      # API en :8080 (fachada REST de la demo)

curl localhost:8080/grpc/order/ORD-1              # unary (GetOrder)
curl "localhost:8080/grpc/orders?customer=Maxi"   # server streaming (ListOrders → lista)
```

## 8. Ventajas y desventajas

**Ventajas**
- Contrato fuerte y stubs generados (multi-lenguaje).
- Binario compacto + HTTP/2 (rápido, multiplexado).
- Streaming nativo en 4 modos.
- Evolución de esquema controlada (campos numerados).

**Desventajas**
- No es *human-readable*; peor DX de debugging que JSON.
- Soporte en navegador limitado (necesita gRPC-Web + proxy).
- Requiere toolchain de protobuf y HTTP/2.

## 9. Trade-offs

Se **gana** rendimiento, tipado fuerte y streaming. Se **resigna** simplicidad y ubicuidad de
REST/JSON (legibilidad, tooling, navegadores). Regla práctica: gRPC para tráfico **interno**
service-to-service y streaming; REST/JSON para APIs **públicas** y de propósito general.

## 10. Referencias

- gRPC — *Introduction / Core concepts*: https://grpc.io/docs/what-is-grpc/introduction/
- Protocol Buffers: https://protobuf.dev/
- gRPC Java: https://github.com/grpc/grpc-java
- gRPC-Web: https://github.com/grpc/grpc-web

---

## Estructura de esta carpeta

```text
grpc/
├── README.md · docker-compose.yml
├── backend/
│   ├── src/main/proto/order.proto   # el CONTRATO gRPC (contract-first)
│   └── src/main/java/com/ar/laboratory/grpc/
│       ├── GrpcApplication.java
│       ├── OrderService.java        # stub simulado: unary + server streaming
│       └── GrpcDemoController.java  # fachada REST para la demo
├── documentacion/  # GRPC.pptx · ADR.md · Diagrama.mmd
└── extras/postman_collection.json
```


---

<!-- diagrama-mermaid -->
## 📊 Diagrama

```mermaid
%% gRPC: del .proto a los stubs; unary y server-streaming sobre HTTP/2
%% Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256
%% LinkedIn: https://www.linkedin.com/in/soriamaximilianorodrigo/
flowchart LR
    PROTO[order.proto - contrato] -->|protoc + grpc-java| STUBS[stubs cliente y servidor]
    subgraph Runtime HTTP/2
      CLI[Cliente] -->|GetOrder req| SRV[Servidor]
      SRV -->|Order resp - unary| CLI
      CLI -->|ListOrders req| SRV
      SRV -->|stream de Order - server streaming| CLI
    end
    STUBS --- CLI
    STUBS --- SRV
    classDef c fill:#0F2A3F,stroke:#14B8A6,color:#fff;
    class PROTO,STUBS c;
```


---

<!-- deck-preview -->
## 🎞️ Presentación

<p align="center">
  <a href="documentacion/GRPC.pdf">
    <img width="70%" src="documentacion/imagenes/deck-preview.png" alt="Deck (primera slide)">
  </a>
</p>

> Deck completo (8 páginas) en [`GRPC.pdf`](documentacion/GRPC.pdf).
