package com.ar.laboratory.cqrs.read;

import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Almacén de LECTURA (en memoria para la demo). Guarda vistas ya denormalizadas. En un
 * sistema real sería una base/índice optimizado para consultas (ej. Elasticsearch, una
 * réplica de lectura o una tabla materializada), separada del almacén de escritura.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Repository
public class ProductReadStore {

    private final Map<String, ProductView> views = new ConcurrentHashMap<>();

    public void put(ProductView view) {
        views.put(view.id(), view);
    }

    public Optional<ProductView> findById(String id) {
        return Optional.ofNullable(views.get(id));
    }

    public List<ProductView> findAll() {
        Collection<ProductView> all = views.values();
        return all.stream().sorted((a, b) -> a.name().compareToIgnoreCase(b.name())).toList();
    }
}
