package com.ar.laboratory.bff;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Demo del patrón Backend for Frontend (BFF).
 *
 * <p>Un backend dedicado a un tipo de cliente (aquí, la app móvil) que <b>agrega</b> datos de
 * varios servicios y los <b>adapta</b> a lo que esa pantalla necesita: una sola llamada, una
 * respuesta a medida. Evita que el cliente haga muchas llamadas y reciba datos de más.</p>
 *
 * <p>Los servicios (users, orders, recommendations) están simulados como controllers internos
 * para que la demo sea autocontenida.</p>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@SpringBootApplication
public class BffApplication {

    public static void main(String[] args) {
        SpringApplication.run(BffApplication.class, args);
    }
}
