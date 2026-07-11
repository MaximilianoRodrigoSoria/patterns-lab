package com.ar.laboratory.apikeys;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Demo de autenticación por API Key: un filtro propio ({@link ApiKeyFilter}) valida el header
 * {@code X-API-Key} contra un store en memoria ({@link ApiKeyStore}) antes de dejar pasar la
 * petición a los endpoints protegidos bajo {@code /api/*}. No usa Spring Security: es un filtro
 * de servlet simple para mostrar el concepto sin el ruido de un framework de seguridad completo.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@SpringBootApplication
public class ApiKeysApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiKeysApplication.class, args);
    }
}
