package com.ar.laboratory.restgraphql;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Verifica el corazón del módulo: la selección de campos evita el over-fetching.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
class GraphqlLiteControllerTest {

    private final GraphqlLiteController controller = new GraphqlLiteController(new Catalog());

    @Test
    void solo_devuelve_los_campos_pedidos() {
        List<Map<String, Object>> res = controller.query("id,name");
        assertEquals(3, res.size());
        Map<String, Object> first = res.get(0);
        assertTrue(first.containsKey("id"));
        assertTrue(first.containsKey("name"));
        assertFalse(first.containsKey("price"), "no debe hacer over-fetching de price");
        assertFalse(first.containsKey("description"));
        assertFalse(first.containsKey("reviews"));
    }

    @Test
    void proyecta_campos_anidados_de_reviews() {
        List<Map<String, Object>> res = controller.query("id,reviews.rating");
        Map<String, Object> p1 = res.get(0);
        assertTrue(p1.containsKey("reviews"));
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> reviews = (List<Map<String, Object>>) p1.get("reviews");
        assertEquals(2, reviews.size());
        assertTrue(reviews.get(0).containsKey("rating"));
        assertFalse(reviews.get(0).containsKey("author"), "solo se pidió rating");
    }

    @Test
    void rest_devuelve_el_producto_completo() {
        Catalog.Product p = new Catalog().byId("P1");
        assertEquals("Teclado mecánico", p.name());
        assertEquals(2, p.reviews().size());
    }
}
