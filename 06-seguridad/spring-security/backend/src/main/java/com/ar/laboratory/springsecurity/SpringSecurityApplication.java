package com.ar.laboratory.springsecurity;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto de entrada de la demo de Spring Security básico.
 *
 * <p>Este módulo muestra el flujo mínimo de autenticación y autorización de Spring Security:
 * un {@link SecurityFilterChain} declarativo, usuarios en memoria
 * ({@link org.springframework.security.provisioning.InMemoryUserDetailsManager}), HTTP Basic
 * como esquema de autenticación y autorización por rol sobre distintos endpoints.</p>
 *
 * <p>Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 -
 * https://www.linkedin.com/in/soriamaximilianorodrigo/</p>
 */
@SpringBootApplication
public class SpringSecurityApplication {

    public static void main(String[] args) {
        SpringApplication.run(SpringSecurityApplication.class, args);
    }
}
