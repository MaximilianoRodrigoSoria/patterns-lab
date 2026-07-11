package com.ar.laboratory.restgraphql;

import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Fuente de datos en memoria: productos con reviews anidadas.
 * El mismo grafo lo consumen la API REST y la API GraphQL-style.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Component
public class Catalog {

    public record Review(String author, int rating, String comment) {}

    public record Product(String id, String name, long priceCents, String description,
                          String category, List<Review> reviews) {}

    private final List<Product> products = List.of(
            new Product("P1", "Teclado mecánico", 89990, "Switches marrones, hot-swap", "Periféricos",
                    List.of(new Review("Maxi", 5, "Excelente tacto"),
                            new Review("Jona", 4, "Un poco ruidoso"))),
            new Product("P2", "Monitor 27\" 144Hz", 329990, "IPS, 1440p", "Monitores",
                    List.of(new Review("Migue", 5, "Colores muy fieles"))),
            new Product("P3", "Mouse inalámbrico", 45990, "8000 DPI, 70g", "Periféricos",
                    List.of())
    );

    public List<Product> all() {
        return products;
    }

    public Product byId(String id) {
        return products.stream().filter(p -> p.id().equals(id)).findFirst().orElse(null);
    }
}
