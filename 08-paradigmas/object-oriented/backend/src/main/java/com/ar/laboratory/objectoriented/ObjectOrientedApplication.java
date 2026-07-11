package com.ar.laboratory.objectoriented;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Demo del paradigma <b>orientado a objetos (POO)</b>: el mismo total del carrito se resuelve con
 * <b>objetos que colaboran</b> y exhiben los cuatro pilares:
 * <ul>
 *   <li><b>Abstracción</b> — la interfaz {@code Discount} define <i>qué</i> hace un descuento.</li>
 *   <li><b>Encapsulamiento</b> — {@code Cart}/{@code Item} esconden su estado tras métodos.</li>
 *   <li><b>Herencia</b> — {@code PercentageDiscount} y {@code FixedDiscount} implementan la interfaz.</li>
 *   <li><b>Polimorfismo</b> — el carrito aplica una lista de {@code Discount} sin conocer su tipo.</li>
 * </ul>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@SpringBootApplication
public class ObjectOrientedApplication {

    public static void main(String[] args) {
        SpringApplication.run(ObjectOrientedApplication.class, args);
    }
}
