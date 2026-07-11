package com.ar.laboratory.functional;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Demo del paradigma <b>funcional</b> en Java: el total del carrito se calcula con
 * <b>funciones puras</b> (sin efectos secundarios), <b>datos inmutables</b>, {@code Stream} con
 * {@code map}/{@code filter}/{@code reduce}, {@code Function}/{@code BiFunction} y
 * <b>composición de funciones</b> ({@code andThen}). No se muta estado: se transforman valores.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@SpringBootApplication
public class FunctionalApplication {

    public static void main(String[] args) {
        SpringApplication.run(FunctionalApplication.class, args);
    }
}
