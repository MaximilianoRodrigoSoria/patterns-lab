package com.ar.laboratory.softdelete;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

/**
 * Producto con borrado lógico.
 *
 * <ul>
 *   <li>{@link SQLDelete}: reemplaza el {@code DELETE} físico por un {@code UPDATE ... SET deleted = true}.</li>
 *   <li>{@link SQLRestriction}: agrega {@code deleted = false} a TODA consulta de la entidad,
 *       así los borrados quedan ocultos sin tocar cada query.</li>
 * </ul>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Entity
@Table(name = "products")
@SQLDelete(sql = "UPDATE products SET deleted = true WHERE id = ?")
@SQLRestriction("deleted = false")
public class Product {

    @Id
    private Long id;

    private String name;

    private long priceCents;

    /** Bandera de borrado lógico: nunca se expone en la API, la maneja el patrón. */
    private boolean deleted = false;

    protected Product() {
    }

    public Product(Long id, String name, long priceCents) {
        this.id = id;
        this.name = name;
        this.priceCents = priceCents;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public long getPriceCents() {
        return priceCents;
    }

    public boolean isDeleted() {
        return deleted;
    }
}
