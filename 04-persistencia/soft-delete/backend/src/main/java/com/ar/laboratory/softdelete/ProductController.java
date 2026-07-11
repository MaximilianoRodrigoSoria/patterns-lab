package com.ar.laboratory.softdelete;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * API de productos.
 *
 * <ul>
 *   <li>{@code GET /products}: lista los activos (los borrados no aparecen).</li>
 *   <li>{@code DELETE /products/{id}}: borrado lógico (marca deleted = true).</li>
 *   <li>{@code GET /products/all-including-deleted}: SQL nativo, muestra que la fila sigue viva.</li>
 * </ul>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@RestController
@RequestMapping("/products")
public class ProductController {

    private final ProductService service;

    public ProductController(ProductService service) {
        this.service = service;
    }

    public record ProductView(Long id, String name, long priceCents) {
        static ProductView of(Product p) {
            return new ProductView(p.getId(), p.getName(), p.getPriceCents());
        }
    }

    @GetMapping
    public List<ProductView> listActive() {
        return service.listActive().stream().map(ProductView::of).toList();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.softDelete(id);
        return ResponseEntity.noContent().build();
    }

    /** Query nativa: revela que el producto "borrado" sigue en la tabla con deleted = true. */
    @GetMapping("/all-including-deleted")
    public List<Map<String, Object>> allIncludingDeleted() {
        return service.listAllIncludingDeleted().stream()
                .map(row -> Map.of(
                        "id", row[0],
                        "name", row[1],
                        "priceCents", row[2],
                        "deleted", row[3]))
                .toList();
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> onNotFound(IllegalArgumentException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", "not_found", "detail", ex.getMessage()));
    }
}
