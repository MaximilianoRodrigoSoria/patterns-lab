package com.ar.laboratory.aopcache.example;

import com.ar.laboratory.aopcache.shared.CachingAspect;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * API REST de demostracion del aspecto de cache.
 *
 * <ul>
 *   <li>GET /api/v1/products/{id} -> 1a vez MISS (tarda ~1.2s); 2a vez HIT (instantaneo).</li>
 *   <li>GET /api/v1/cache-stats   -> contadores de hits/misses y entradas cacheadas.</li>
 * </ul>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@RestController
public class ProductController {

    private final ProductService productService;
    private final CachingAspect cachingAspect;

    public ProductController(ProductService productService, CachingAspect cachingAspect) {
        this.productService = productService;
        this.cachingAspect = cachingAspect;
    }

    @GetMapping("/api/v1/products/{id}")
    public ProductResponse getProduct(@PathVariable long id) {
        return productService.findById(id);
    }

    @GetMapping("/api/v1/cache-stats")
    public Map<String, Long> stats() {
        return Map.of(
                "hits", cachingAspect.getHits(),
                "misses", cachingAspect.getMisses(),
                "entries", (long) cachingAspect.getEntries());
    }
}
