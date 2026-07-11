package com.ar.laboratory.grpc;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Demo conceptual de gRPC: RPC <b>contract-first</b> a partir de un {@code .proto}, con mensajes
 * binarios (Protocol Buffers) sobre HTTP/2 y cuatro modos de llamada (unary y streaming).
 *
 * <p>Para mantener la demo auto-contenida y sin el plugin de codegen de protobuf, el "stub" se
 * escribe a mano como una interfaz y se expone por una fachada REST. El foco está en los
 * conceptos y en la comparación con REST; el {@code order.proto} vive en {@code src/main/proto}.</p>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@SpringBootApplication
public class GrpcApplication {

    public static void main(String[] args) {
        SpringApplication.run(GrpcApplication.class, args);
    }
}
