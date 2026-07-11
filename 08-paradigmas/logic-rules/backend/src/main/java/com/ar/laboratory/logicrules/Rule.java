package com.ar.laboratory.logicrules;

import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Predicate;

/**
 * Una <b>regla</b> declarativa: <i>condición → conclusión</i>. La condición ({@code when}) es un
 * predicado sobre la memoria de trabajo (los hechos); la conclusión ({@code then}) agrega hechos
 * derivados. El desarrollador declara QUÉ debe pasar, no CÓMO recorrerlo: de eso se encarga el
 * motor.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
public record Rule(String name,
                   String description,
                   Predicate<Map<String, Object>> when,
                   Consumer<Map<String, Object>> then) {
}
