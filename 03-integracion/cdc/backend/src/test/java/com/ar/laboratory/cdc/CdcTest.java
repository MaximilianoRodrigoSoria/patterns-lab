package com.ar.laboratory.cdc;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifica que cada operación de datos deja un evento de cambio en el log, con LSN creciente y
 * la operación correcta.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
class CdcTest {

    private final ChangeLog changeLog = new ChangeLog();
    private final ProductRepository repo = new ProductRepository(changeLog);

    @Test
    void cadaOperacionGeneraUnEventoDeCambio() {
        repo.insert("P1", "Teclado", 1500);
        repo.update("P1", "Teclado", 1300);
        repo.delete("P1");

        var changes = changeLog.all();
        assertThat(changes).extracting(ChangeLog.ChangeEvent::op)
                .containsExactly("INSERT", "UPDATE", "DELETE");
        assertThat(changes).extracting(ChangeLog.ChangeEvent::lsn)
                .containsExactly(0L, 1L, 2L);
        assertThat(changes.get(2).after()).isNull(); // DELETE no tiene after-image
    }
}
