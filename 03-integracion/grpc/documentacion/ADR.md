# ADR-001 — Comunicación interna con gRPC (contract-first)

- **Estado:** Aceptado
- **Fecha:** 2026-07-06
- **Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)
- **Contexto del módulo:** `patterns-lab/03-integracion/grpc`

## Contexto

Para comunicación service-to-service de baja latencia y alto volumen, REST/JSON puede resultar
pesado y sin contrato fuerte ni streaming nativo.

## Decisión

Usar **gRPC** para el tráfico interno: contrato **contract-first** en `.proto`, stubs generados
(cliente/servidor, multi-lenguaje), mensajes **binarios** (protobuf) sobre **HTTP/2** y
**streaming** en 4 modos. Para APIs públicas/navegador se mantiene REST/JSON.

## Alternativas consideradas

1. **REST/JSON** — universal y legible; se usa para lo público (módulo `rest-vs-graphql`).
2. **GraphQL** — el cliente elige campos; otro trade-off.
3. **Thrift/Avro** — RPC binarios alternativos.

## Consecuencias

**Positivas**
- Tipado fuerte, binario compacto, HTTP/2 y streaming; multi-lenguaje.

**Negativas / riesgos**
- No legible; navegador limitado (gRPC-Web + proxy); toolchain de protobuf.

## Cumplimiento

- El `.proto` es la fuente de verdad del contrato.
- Los campos se numeran para evolución compatible del esquema.
- gRPC para interno; REST/JSON para el borde público.
