package com.ar.laboratory.metaprogramming;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifica que el introspector descubre por reflexión el schema anotado de {@link Product} y que
 * puede invocar un método por nombre (dynamic dispatch).
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
class IntrospectorTest {

    private final Introspector introspector = new Introspector();

    @Test
    void descubreSchemaAnotadoPorReflexion() {
        Introspector.ClassSchema schema = introspector.describe(Product.class);

        assertThat(schema.type()).isEqualTo("Product");
        assertThat(schema.description()).isEqualTo("Producto del catálogo");
        assertThat(schema.fields()).extracting(Introspector.FieldInfo::name)
                .contains("sku", "name", "priceCents", "stock");
        // priceCents está marcado sensible por la anotación
        assertThat(schema.fields())
                .anyMatch(f -> f.name().equals("priceCents") && f.sensitive());
        // solo los métodos anotados con @Describe entran al schema
        assertThat(schema.methods()).extracting(Introspector.MethodInfo::name)
                .contains("priceWithTax", "isAvailable");
    }

    @Test
    void invocaMetodoPorNombre() throws Exception {
        Product p = new Product("SKU-1", "Teclado", 10000L, 5);
        Object result = introspector.invokeNoArg(p, "priceWithTax");
        assertThat(result).isEqualTo(12100L);   // 10000 * 1.21
    }
}
