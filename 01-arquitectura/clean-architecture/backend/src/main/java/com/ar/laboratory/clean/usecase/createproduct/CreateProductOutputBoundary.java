package com.ar.laboratory.clean.usecase.createproduct;

/**
 * Output boundary: la interfaz que el caso de uso invoca para entregar su resultado. La
 * implementa un presenter (adaptador). El interactor no conoce cómo se presenta el dato.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
public interface CreateProductOutputBoundary {

    void present(CreateProductResponse response);
}
