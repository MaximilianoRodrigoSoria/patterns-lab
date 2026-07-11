package com.ar.laboratory.strangler.ops;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * Sistema NUEVO (el reemplazo). Mismo contrato, mejor comportamiento: aplica un descuento y
 * enriquece el catálogo. El nombre del bean ("modern") lo usa la fachada para enrutar.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Component("modern")
public class ModernProductOps implements ProductOps {

    @Override
    public Map<String, Object> price(String sku) {
        // el nuevo sistema aplica un 10% de descuento
        return Map.of("sku", sku, "priceCents", 180000, "discountApplied", true, "servedBy", "modern");
    }

    @Override
    public List<Map<String, Object>> catalog() {
        return List.of(
                Map.of("sku", "KB-01", "name", "Teclado mecanico", "inStock", true, "servedBy", "modern"),
                Map.of("sku", "MS-02", "name", "Mouse ergonomico", "inStock", true, "servedBy", "modern"),
                Map.of("sku", "HP-03", "name", "Auriculares", "inStock", false, "servedBy", "modern"));
    }
}
