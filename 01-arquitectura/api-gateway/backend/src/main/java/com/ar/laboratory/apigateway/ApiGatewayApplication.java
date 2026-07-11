package com.ar.laboratory.apigateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Demo del patrón API Gateway.
 *
 * <p>Un único punto de entrada delante de varios servicios: enruta cada request al servicio
 * correcto y concentra preocupaciones transversales del borde (autenticación por API key,
 * logging, y — en un sistema real — rate limiting, CORS, TLS, agregación).</p>
 *
 * <p>Para que la demo sea autocontenida, los "servicios" (users, orders) viven como
 * controllers internos en la misma app; el gateway los llama por HTTP como si fueran remotos.</p>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@SpringBootApplication
public class ApiGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
    }
}
