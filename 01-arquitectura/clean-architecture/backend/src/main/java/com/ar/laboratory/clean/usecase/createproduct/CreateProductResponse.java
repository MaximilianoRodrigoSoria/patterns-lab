package com.ar.laboratory.clean.usecase.createproduct;

/**
 * Response model (modelo de salida del caso de uso). Cruza el output boundary hacia el
 * presenter. Datos crudos del resultado, sin formato de presentación.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
public record CreateProductResponse(String id, String name, int priceCents) {
}
