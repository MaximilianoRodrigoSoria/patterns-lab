package com.ar.laboratory.cqrs.read;

/**
 * Modelo de LECTURA: denormalizado y listo para mostrar. Trae el precio ya formateado y
 * una etiqueta de disponibilidad calculada, para que la consulta no tenga que derivar nada.
 * Optimizado para leer rápido, no para las reglas de negocio.
 *
 * <p>{@code priceCents} se conserva para poder recomputar la vista ante nuevos eventos;
 * {@code priceLabel} y {@code availability} son campos derivados (denormalización).</p>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
public record ProductView(String id, String name, int priceCents, String priceLabel, int stock, String availability) {

    public static ProductView of(String id, String name, int priceCents, int stock) {
        // Locale.US para un formato determinista (coma para miles, punto decimal),
        // independiente del locale del JVM donde corra el contenedor.
        String label = String.format(java.util.Locale.US, "$%,.2f", priceCents / 100.0);
        String availability = stock > 0 ? "EN STOCK" : "SIN STOCK";
        return new ProductView(id, name, priceCents, label, stock, availability);
    }

    public ProductView withStock(int newStock) {
        return of(id, name, priceCents, newStock);
    }

    public ProductView withPrice(int newPriceCents) {
        return of(id, name, newPriceCents, stock);
    }
}
