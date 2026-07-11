package com.ar.laboratory.clean.entities;

/**
 * Entidad (Enterprise Business Rules): la capa más interna. No sabe nada del exterior;
 * encapsula las reglas más estables del negocio (precio positivo).
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
public class Product {

    private final String id;
    private final String name;
    private final int priceCents;

    public Product(String id, String name, int priceCents) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("El nombre no puede estar vacio");
        }
        if (priceCents <= 0) {
            throw new IllegalArgumentException("El precio debe ser positivo");
        }
        this.id = id;
        this.name = name;
        this.priceCents = priceCents;
    }

    public String id() {
        return id;
    }

    public String name() {
        return name;
    }

    public int priceCents() {
        return priceCents;
    }
}
