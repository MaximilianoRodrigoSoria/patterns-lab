package com.ar.laboratory.metaprogramming;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Demo del paradigma de <b>metaprogramación</b>: un programa que inspecciona y manipula la
 * estructura de otros tipos <b>en tiempo de ejecución</b> mediante <b>reflection</b>
 * ({@code java.lang.reflect}) y <b>anotaciones custom</b> ({@link Describe}).
 *
 * <p>En lugar de escribir a mano el "schema" de una clase o el ruteo a un método, se <b>descubre</b>
 * por reflexión: qué campos y métodos existen, qué anotaciones llevan, y con esa metadata se
 * genera información dinámica o se invocan métodos por nombre. Es el mismo principio que usan
 * frameworks como Spring, Jackson o JPA por debajo.</p>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@SpringBootApplication
public class MetaprogrammingApplication {

    public static void main(String[] args) {
        SpringApplication.run(MetaprogrammingApplication.class, args);
    }
}
