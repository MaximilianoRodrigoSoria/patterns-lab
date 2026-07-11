package com.ar.laboratory.auditoria;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifica el patrón: al crear un documento se llenan createdAt/createdBy solos; al actualizarlo
 * (con otro usuario en el contexto) cambian updatedAt/updatedBy pero se conservan los de creación.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@SpringBootTest
class AuditoriaTest {

    @Autowired
    private DocumentService service;

    @AfterEach
    void limpiar() {
        UserContext.clear();
    }

    @Test
    void alCrearSeLlenanCreatedAtYCreatedBy() {
        UserContext.set("maxi");

        Document doc = service.create("Acta", "contenido inicial");

        assertThat(doc.getCreatedAt()).isNotNull();
        assertThat(doc.getUpdatedAt()).isNotNull();
        assertThat(doc.getCreatedBy()).isEqualTo("maxi");
        assertThat(doc.getUpdatedBy()).isEqualTo("maxi");
    }

    @Test
    void alActualizarCambiaUpdatedByPeroSeConservaCreatedBy() throws InterruptedException {
        UserContext.set("maxi");
        Document creado = service.create("Acta", "v1");
        var createdAt = creado.getCreatedAt();

        Thread.sleep(10);

        // Otro usuario edita el mismo documento.
        UserContext.set("ana");
        Document editado = service.update(creado.getId(), "Acta", "v2");

        assertThat(editado.getCreatedBy()).isEqualTo("maxi");   // se conserva
        assertThat(editado.getUpdatedBy()).isEqualTo("ana");    // cambia
        assertThat(editado.getCreatedAt()).isEqualTo(createdAt); // no cambia
        assertThat(editado.getUpdatedAt()).isAfter(createdAt);   // avanza
    }

    @Test
    void sinUsuarioEnContextoCaeASystem() {
        Document doc = service.create("Anon", "sin header");

        assertThat(doc.getCreatedBy()).isEqualTo("system");
    }
}
