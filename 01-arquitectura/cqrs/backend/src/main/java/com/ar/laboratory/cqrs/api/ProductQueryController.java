package com.ar.laboratory.cqrs.api;

import com.ar.laboratory.cqrs.read.ProductQueryService;
import com.ar.laboratory.cqrs.read.ProductView;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Lado CONSULTA de la API: solo lee el read model (vistas denormalizadas).
 *
 * <pre>
 *   GET /api/v1/queries/products         lista de vistas
 *   GET /api/v1/queries/products/{id}    una vista
 * </pre>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@RestController
@RequestMapping("/api/v1/queries/products")
public class ProductQueryController {

    private final ProductQueryService queryService;

    public ProductQueryController(ProductQueryService queryService) {
        this.queryService = queryService;
    }

    @GetMapping
    public List<ProductView> list() {
        return queryService.list();
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductView> byId(@PathVariable String id) {
        return queryService.byId(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
