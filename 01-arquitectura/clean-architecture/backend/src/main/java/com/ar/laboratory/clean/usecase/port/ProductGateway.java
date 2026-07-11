package com.ar.laboratory.clean.usecase.port;

import com.ar.laboratory.clean.entities.Product;

import java.util.List;

/**
 * Gateway (output port de la capa de casos de uso): abstrae la persistencia. Lo define el
 * caso de uso; lo implementa un adaptador externo. Así la regla de dependencia se respeta:
 * el caso de uso no depende de la base, la base depende del caso de uso.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
public interface ProductGateway {

    Product save(Product product);

    List<Product> findAll();
}
