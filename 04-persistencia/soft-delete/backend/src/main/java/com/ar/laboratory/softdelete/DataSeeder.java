package com.ar.laboratory.softdelete;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Precarga productos de ejemplo para que los curl del README funcionen ni bien levanta.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private final ProductRepository products;

    public DataSeeder(ProductRepository products) {
        this.products = products;
    }

    @Override
    public void run(String... args) {
        products.save(new Product(1L, "Teclado mecánico", 45000));
        products.save(new Product(2L, "Mouse inalámbrico", 25000));
        products.save(new Product(3L, "Monitor 27\"", 320000));
    }
}
