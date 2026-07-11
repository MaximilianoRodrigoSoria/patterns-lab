package com.ar.laboratory.softdelete;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

/**
 * Repositorio de productos.
 *
 * <p>Los métodos derivados de Spring Data ({@code findAll}, {@code findById}) heredan el
 * {@code @SQLRestriction("deleted = false")} de la entidad: nunca ven los borrados. Para
 * demostrar que el registro sigue existiendo, {@link #findAllIncludingDeleted()} usa una
 * <b>query nativa</b> que saltea el filtro de Hibernate.</p>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
public interface ProductRepository extends JpaRepository<Product, Long> {

    /** SQL nativo: ve TODAS las filas, incluidas las borradas lógicamente. */
    @Query(value = "SELECT id, name, price_cents, deleted FROM products", nativeQuery = true)
    List<Object[]> findAllIncludingDeleted();
}
