package com.ar.laboratory.oauth2;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto de entrada de la demo de OAuth2. Levanta un "authorization server" mínimo
 * ({@link TokenController}) que emite JWT HS256 para el flujo {@code client_credentials}, y un
 * "resource server" ({@link ResourceController}) que los valida.
 *
 * <p>Todo el firmado/verificado del JWT se hace a mano con {@code javax.crypto.Mac} en
 * {@link JwtService} — sin librerías de JWT — para que el mecanismo quede a la vista.</p>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@SpringBootApplication
public class Oauth2Application {

    public static void main(String[] args) {
        SpringApplication.run(Oauth2Application.class, args);
    }
}
