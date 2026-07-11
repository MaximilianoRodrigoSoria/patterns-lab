package com.ar.laboratory.softdelete;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Lógica de productos. El borrado es lógico: {@code repo.deleteById} dispara el
 * {@code @SQLDelete} (UPDATE ... SET deleted = true), no un DELETE físico.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Service
public class ProductService {

    private final ProductRepository products;

    public ProductService(ProductRepository products) {
        this.products = products;
    }

    @Transactional(readOnly = true)
    public List<Product> listActive() {
        // Hereda @SQLRestriction("deleted = false"): solo productos vivos.
        return products.findAll();
    }

    @Transactional
    public void softDelete(Long id) {
        if (!products.existsById(id)) {
            throw new IllegalArgumentException("Producto inexistente (o ya borrado): " + id);
        }
        // Gracias a @SQLDelete, esto ejecuta: UPDATE products SET deleted = true WHERE id = ?
        products.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<Object[]> listAllIncludingDeleted() {
        return products.findAllIncludingDeleted();
    }
}
