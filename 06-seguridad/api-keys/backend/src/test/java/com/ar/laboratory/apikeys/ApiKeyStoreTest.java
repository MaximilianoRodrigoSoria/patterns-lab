package com.ar.laboratory.apikeys;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifica el comportamiento del {@link ApiKeyStore}: resolución de keys válidas a su
 * cliente/rol, y ausencia de resultado para keys inexistentes o vacías.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
class ApiKeyStoreTest {

    private final ApiKeyStore store = new ApiKeyStore();

    @Test
    void resuelveKeyValidaDeUsuario() {
        Optional<ApiKeyStore.ApiKeyInfo> info = store.resolve("key-maxi-123");

        assertThat(info).isPresent();
        assertThat(info.get().client()).isEqualTo("acme-corp");
        assertThat(info.get().role()).isEqualTo("USER");
    }

    @Test
    void resuelveKeyValidaDeAdmin() {
        Optional<ApiKeyStore.ApiKeyInfo> info = store.resolve("key-admin-999");

        assertThat(info).isPresent();
        assertThat(info.get().client()).isEqualTo("internal");
        assertThat(info.get().role()).isEqualTo("ADMIN");
    }

    @Test
    void keyInexistenteDevuelveOptionalVacio() {
        assertThat(store.resolve("key-que-no-existe")).isEmpty();
    }

    @Test
    void keyNulaOVaciaDevuelveOptionalVacio() {
        assertThat(store.resolve(null)).isEmpty();
        assertThat(store.resolve("")).isEmpty();
        assertThat(store.resolve("   ")).isEmpty();
    }
}
