package com.ar.laboratory.keycloak;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Demo de integración con <b>Keycloak</b> como Identity Provider (OIDC): Spring actúa como
 * <i>Resource Server</i> y valida los JWT emitidos por Keycloak contra el realm configurado en
 * {@code issuer-uri}, sin conocer contraseñas ni manejar sesiones propias.
 *
 * <p>El flujo completo es: el usuario se autentica contra Keycloak (que emite un JWT firmado con
 * la clave privada del realm), el cliente llama a este backend con el token en el header
 * {@code Authorization: Bearer}, y Spring valida la firma (con la clave pública publicada en el
 * JWKS del realm) y los claims (issuer, expiración, roles) antes de autorizar la petición.</p>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@SpringBootApplication
public class KeycloakApplication {

    public static void main(String[] args) {
        SpringApplication.run(KeycloakApplication.class, args);
    }
}
