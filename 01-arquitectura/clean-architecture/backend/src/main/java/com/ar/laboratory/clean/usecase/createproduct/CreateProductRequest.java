package com.ar.laboratory.clean.usecase.createproduct;

/**
 * Request model (modelo de entrada del caso de uso). Cruza el input boundary. No es un DTO
 * de HTTP: es el contrato del caso de uso, independiente del mecanismo de entrega.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
public record CreateProductRequest(String name, int priceCents) {
}
