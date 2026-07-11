package com.ar.laboratory.jwt;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto de entrada de la demo de emisión y verificación de JWT (HS256).
 *
 * <p>El objetivo didáctico del módulo es mostrar que un JWT no es magia: es un
 * {@code header.payload.signature} en Base64URL donde la firma se calcula con HMAC-SHA256
 * "a mano" (sin librerías como jjwt), usando únicamente {@code javax.crypto.Mac} del JDK.</p>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@SpringBootApplication
public class JwtApplication {

    public static void main(String[] args) {
        SpringApplication.run(JwtApplication.class, args);
    }
}
