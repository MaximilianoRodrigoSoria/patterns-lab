package com.ar.laboratory.multitenancy;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Verifica el patrón: cada tenant ve solo sus clientes (aislamiento por columna discriminadora),
 * un cliente creado bajo un tenant no es visible por otro, y sin tenant activo la operación falla.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@SpringBootTest
class MultiTenancyTest {

    @Autowired
    private CustomerService service;

    @AfterEach
    void limpiar() {
        TenantContext.clear();
    }

    @Test
    void cadaTenantVeSoloSusDatos() {
        TenantContext.set("t-a");
        service.create("A1", "a1@t-a.com");
        service.create("A2", "a2@t-a.com");

        TenantContext.set("t-b");
        service.create("B1", "b1@t-b.com");

        TenantContext.set("t-a");
        assertThat(service.list()).extracting(Customer::getName)
                .containsExactlyInAnyOrder("A1", "A2");

        TenantContext.set("t-b");
        assertThat(service.list()).extracting(Customer::getName)
                .containsExactly("B1");
    }

    @Test
    void unTenantNoPuedeLeerElClienteDeOtro() {
        TenantContext.set("t-c");
        Customer creado = service.create("Secreto", "secreto@t-c.com");

        TenantContext.set("t-d");
        assertThatThrownBy(() -> service.get(creado.getId()))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void sinTenantActivoFalla() {
        assertThatThrownBy(() -> service.list())
                .isInstanceOf(MissingTenantException.class);
    }
}
