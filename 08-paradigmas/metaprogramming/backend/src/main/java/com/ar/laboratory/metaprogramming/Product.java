package com.ar.laboratory.metaprogramming;

/**
 * Clase de dominio de ejemplo, <b>anotada con {@link Describe}</b> a nivel de tipo, campos y
 * método. El introspector no conoce esta clase de antemano: descubre su estructura y estas
 * anotaciones por reflexión en runtime.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Describe("Producto del catálogo")
public class Product {

    @Describe("Identificador único del producto")
    private String sku;

    @Describe("Nombre visible del producto")
    private String name;

    @Describe(value = "Precio en centavos", sensitive = true)
    private long priceCents;

    private int stock;   // sin @Describe: aparece en el schema pero sin descripción

    public Product() {
    }

    public Product(String sku, String name, long priceCents, int stock) {
        this.sku = sku;
        this.name = name;
        this.priceCents = priceCents;
        this.stock = stock;
    }

    @Describe("Indica si hay unidades disponibles")
    public boolean isAvailable() {
        return stock > 0;
    }

    /** Método invocable por nombre desde el introspector (metaprogramación: dynamic dispatch). */
    @Describe("Devuelve el precio con IVA (21%) en centavos")
    public long priceWithTax() {
        return Math.round(priceCents * 1.21);
    }

    public String getSku() { return sku; }
    public String getName() { return name; }
    public long getPriceCents() { return priceCents; }
    public int getStock() { return stock; }
}
