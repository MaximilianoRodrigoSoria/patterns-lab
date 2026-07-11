package com.ar.laboratory.strangler.ops;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * Sistema LEGACY (el que se quiere reemplazar). Precios sin descuentos, catálogo básico.
 * El nombre del bean ("legacy") lo usa la fachada para enrutar.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Component("legacy")
public class LegacyProductOps implements ProductOps {

    @Override
    public Map<String, Object> price(String sku) {
        return Map.of("sku", sku, "priceCents", 200000, "servedBy", "legacy");
    }

    @Override
    public List<Map<String, Object>> catalog() {
        return List.of(
                Map.of("sku", "KB-01", "name", "Teclado", "servedBy", "legacy"),
                Map.of("sku", "MS-02", "name", "Mouse", "servedBy", "legacy"));
    }
}
