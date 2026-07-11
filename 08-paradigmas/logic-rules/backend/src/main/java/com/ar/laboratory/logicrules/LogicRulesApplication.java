package com.ar.laboratory.logicrules;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Demo del paradigma <b>lógico / declarativo por reglas</b>. En vez de escribir el algoritmo del
 * total, se declaran <b>HECHOS</b> (vip, subtotal) y <b>REGLAS</b> (condición → conclusión), y un
 * pequeño <b>motor de inferencia</b> (forward chaining) deduce el resultado disparando reglas hasta
 * llegar a un punto fijo. Es la idea detrás de Prolog/Datalog y de los motores de reglas (Drools),
 * aquí simulada con un engine simple.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@SpringBootApplication
public class LogicRulesApplication {

    public static void main(String[] args) {
        SpringApplication.run(LogicRulesApplication.class, args);
    }
}
