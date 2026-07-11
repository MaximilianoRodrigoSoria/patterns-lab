package com.ar.laboratory.strangler.ops;

import java.util.List;
import java.util.Map;

/**
 * Contrato común que exponen tanto el sistema legacy como el nuevo. La fachada elige la
 * implementación por operación; el cliente ve el mismo contrato durante toda la migración.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
public interface ProductOps {

    /** Precio de un SKU. Incluye "servedBy" para ver qué sistema respondió. */
    Map<String, Object> price(String sku);

    /** Catálogo de productos. */
    List<Map<String, Object>> catalog();
}
