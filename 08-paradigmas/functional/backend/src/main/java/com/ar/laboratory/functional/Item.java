package com.ar.laboratory.functional;

/**
 * Ítem <b>inmutable</b> del carrito (record: campos finales, sin setters). En el estilo funcional
 * los datos no se mutan; se crean nuevos valores a partir de los existentes.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
public record Item(String name, double unitPrice, int qty) {
}
