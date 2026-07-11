package com.ar.laboratory.softdelete;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifica el patrón: al borrar un producto desaparece de las consultas normales (@SQLRestriction),
 * pero la fila sigue existiendo en la tabla con deleted = true (visible por SQL nativo).
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@SpringBootTest
class SoftDeleteTest {

    @Autowired
    private ProductService service;

    @Autowired
    private ProductRepository products;

    @Test
    void borrarOcultaDeLasConsultasPeroConservaLaFila() {
        products.save(new Product(100L, "Temporal", 1000));
        long activosAntes = service.listActive().size();
        long totalAntes = service.listAllIncludingDeleted().size();

        service.softDelete(100L);

        // Ya no aparece en las consultas normales (hereda deleted = false).
        assertThat(service.listActive()).noneMatch(p -> p.getId().equals(100L));
        assertThat(service.listActive().size()).isEqualTo(activosAntes - 1);

        // Pero la fila sigue en la tabla: el total por SQL nativo no cambió.
        assertThat(service.listAllIncludingDeleted().size()).isEqualTo(totalAntes);
        boolean sigueConDeletedTrue = service.listAllIncludingDeleted().stream()
                .anyMatch(row -> ((Number) row[0]).longValue() == 100L
                        && Boolean.TRUE.equals(row[3]));
        assertThat(sigueConDeletedTrue).isTrue();
    }

    @Test
    void findByIdNoDevuelveLosBorrados() {
        products.save(new Product(101L, "Otro temporal", 1000));
        service.softDelete(101L);

        assertThat(products.findById(101L)).isEmpty();
    }
}
