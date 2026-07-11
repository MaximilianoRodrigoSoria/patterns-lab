package com.ar.laboratory.cqrs.write;

/**
 * Modelo de ESCRITURA (aggregate). Normalizado y orientado a la consistencia del negocio:
 * valida invariantes (stock no negativo, precio positivo). No está pensado para consultas.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
public class Product {

    private final String id;
    private String name;
    private int priceCents;
    private int stock;

    public Product(String id, String name, int priceCents, int stock) {
        if (priceCents <= 0) {
            throw new IllegalArgumentException("El precio debe ser positivo");
        }
        if (stock < 0) {
            throw new IllegalArgumentException("El stock no puede ser negativo");
        }
        this.id = id;
        this.name = name;
        this.priceCents = priceCents;
        this.stock = stock;
    }

    public void adjustStock(int delta) {
        int updated = this.stock + delta;
        if (updated < 0) {
            throw new IllegalArgumentException("Stock insuficiente para el ajuste solicitado");
        }
        this.stock = updated;
    }

    public void changePrice(int newPriceCents) {
        if (newPriceCents <= 0) {
            throw new IllegalArgumentException("El precio debe ser positivo");
        }
        this.priceCents = newPriceCents;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getPriceCents() {
        return priceCents;
    }

    public int getStock() {
        return stock;
    }
}
