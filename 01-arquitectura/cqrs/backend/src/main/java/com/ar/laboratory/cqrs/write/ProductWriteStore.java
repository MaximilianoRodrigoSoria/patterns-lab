package com.ar.laboratory.cqrs.write;

import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Almacén de ESCRITURA (en memoria para la demo). En un sistema real sería una base
 * transaccional normalizada, distinta de la base optimizada para lectura.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Repository
public class ProductWriteStore {

    private final Map<String, Product> byId = new ConcurrentHashMap<>();

    public void save(Product product) {
        byId.put(product.getId(), product);
    }

    public Optional<Product> findById(String id) {
        return Optional.ofNullable(byId.get(id));
    }
}
