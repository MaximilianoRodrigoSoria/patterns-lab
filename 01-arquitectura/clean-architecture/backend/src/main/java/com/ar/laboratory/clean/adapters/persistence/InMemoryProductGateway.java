package com.ar.laboratory.clean.adapters.persistence;

import com.ar.laboratory.clean.entities.Product;
import com.ar.laboratory.clean.usecase.port.ProductGateway;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Adaptador de persistencia (Frameworks & Drivers): implementa el gateway del caso de uso.
 * Intercambiable por uno JPA sin tocar entidades ni casos de uso.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Repository
public class InMemoryProductGateway implements ProductGateway {

    private final Map<String, Product> store = new ConcurrentHashMap<>();

    @Override
    public Product save(Product product) {
        store.put(product.id(), product);
        return product;
    }

    @Override
    public List<Product> findAll() {
        return List.copyOf(store.values());
    }
}
