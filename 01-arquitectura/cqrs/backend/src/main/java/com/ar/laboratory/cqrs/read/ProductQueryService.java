package com.ar.laboratory.cqrs.read;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Lado CONSULTA: solo lee del read model. No toca el write store ni ejecuta reglas de
 * negocio; devuelve vistas listas para pantalla.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Service
public class ProductQueryService {

    private final ProductReadStore readStore;

    public ProductQueryService(ProductReadStore readStore) {
        this.readStore = readStore;
    }

    public List<ProductView> list() {
        return readStore.findAll();
    }

    public Optional<ProductView> byId(String id) {
        return readStore.findById(id);
    }
}
