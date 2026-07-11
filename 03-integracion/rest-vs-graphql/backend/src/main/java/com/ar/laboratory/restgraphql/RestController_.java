package com.ar.laboratory.restgraphql;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * API REST clásica: recursos con forma FIJA. El servidor decide qué campos devuelve.
 * Efectos típicos:
 *  - over-fetching: te llega description/reviews aunque solo querías el nombre.
 *  - under-fetching: para armar una vista necesitás varias llamadas (N+1 de red).
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@RestController
@RequestMapping("/rest/products")
public class RestController_ {

    private final Catalog catalog;

    public RestController_(Catalog catalog) {
        this.catalog = catalog;
    }

    /** Devuelve SIEMPRE el producto completo (over-fetching si solo querías id+name). */
    @GetMapping
    public List<Catalog.Product> list() {
        return catalog.all();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Catalog.Product> byId(@PathVariable String id) {
        Catalog.Product p = catalog.byId(id);
        return p == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(p);
    }
}
