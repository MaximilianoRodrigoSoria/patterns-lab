package com.ar.laboratory.clean.usecase.createproduct;

/**
 * Input boundary: la interfaz que el adaptador de entrada (controller) usa para disparar el
 * caso de uso. Desacopla el mecanismo de entrega del caso de uso.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
public interface CreateProductInputBoundary {

    void execute(CreateProductRequest request, CreateProductOutputBoundary output);
}
