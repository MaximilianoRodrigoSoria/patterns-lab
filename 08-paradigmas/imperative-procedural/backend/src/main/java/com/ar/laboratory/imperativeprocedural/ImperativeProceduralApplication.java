package com.ar.laboratory.imperativeprocedural;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Demo del paradigma <b>imperativo / procedural</b>: el programa es una secuencia de instrucciones
 * que <b>mutan estado</b> paso a paso. El cálculo del total del carrito se hace con bucles
 * {@code for}, variables temporales y asignaciones sucesivas, describiendo el <i>CÓMO</i> del
 * algoritmo (a diferencia del estilo declarativo, que describe el <i>QUÉ</i>).
 *
 * <p>El mismo problema de negocio (total de un carrito con descuentos) se resuelve en los cuatro
 * módulos de la categoría <i>Paradigmas</i> para notar el contraste de estilo.</p>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@SpringBootApplication
public class ImperativeProceduralApplication {

    public static void main(String[] args) {
        SpringApplication.run(ImperativeProceduralApplication.class, args);
    }
}
