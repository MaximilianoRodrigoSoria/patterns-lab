package com.ar.laboratory.restgraphql;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * API "GraphQL-style" (conceptual): UNA sola query con SELECCIÓN de campos.
 * El CLIENTE decide qué campos quiere -> sin over/under-fetching y una sola llamada.
 *
 * Campos soportados: id, name, price, description, category, reviews.author,
 * reviews.rating, reviews.comment. (En GraphQL real esto lo resuelve el esquema + resolvers).
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@RestController
public class GraphqlLiteController {

    private final Catalog catalog;

    public GraphqlLiteController(Catalog catalog) {
        this.catalog = catalog;
    }

    /**
     * @param fields lista separada por comas de los campos pedidos por el cliente.
     *               Ej: "id,name" o "id,name,price,reviews.rating".
     */
    @GetMapping("/graphql-lite")
    public List<Map<String, Object>> query(@RequestParam(defaultValue = "id,name") String fields) {
        List<String> requested = List.of(fields.split(","));
        List<Map<String, Object>> out = new ArrayList<>();
        for (Catalog.Product p : catalog.all()) {
            out.add(project(p, requested));
        }
        return out;
    }

    /** Proyecta solo los campos pedidos (el "resolver" de la selección). */
    private Map<String, Object> project(Catalog.Product p, List<String> fields) {
        Map<String, Object> node = new LinkedHashMap<>();
        if (fields.contains("id")) node.put("id", p.id());
        if (fields.contains("name")) node.put("name", p.name());
        if (fields.contains("price")) node.put("price", p.priceCents());
        if (fields.contains("description")) node.put("description", p.description());
        if (fields.contains("category")) node.put("category", p.category());

        List<String> reviewFields = fields.stream().filter(f -> f.startsWith("reviews.")).toList();
        if (!reviewFields.isEmpty()) {
            List<Map<String, Object>> reviews = new ArrayList<>();
            for (Catalog.Review r : p.reviews()) {
                Map<String, Object> rn = new LinkedHashMap<>();
                if (reviewFields.contains("reviews.author")) rn.put("author", r.author());
                if (reviewFields.contains("reviews.rating")) rn.put("rating", r.rating());
                if (reviewFields.contains("reviews.comment")) rn.put("comment", r.comment());
                reviews.add(rn);
            }
            node.put("reviews", reviews);
        }
        return node;
    }
}
