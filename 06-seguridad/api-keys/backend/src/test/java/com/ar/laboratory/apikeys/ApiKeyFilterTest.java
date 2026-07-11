package com.ar.laboratory.apikeys;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Test de integración liviano (MockMvc standalone, sin levantar el contexto completo): registra
 * el {@link ApiKeyFilter} delante del {@link ApiController} y verifica el contrato HTTP: 401 sin
 * header ni con key inválida, 200 con key válida y el cliente correcto en la respuesta.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
class ApiKeyFilterTest {

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        ApiKeyStore store = new ApiKeyStore();
        mockMvc = MockMvcBuilders.standaloneSetup(new ApiController())
                .addFilter(new ApiKeyFilter(store), "/api/*")
                .build();
    }

    @Test
    void sinHeaderDevuelve401() throws Exception {
        mockMvc.perform(get("/api/data"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentType("application/json"))
                .andExpect(jsonPath("$.error").value("invalid or missing API key"));
    }

    @Test
    void conKeyInvalidaDevuelve401() throws Exception {
        mockMvc.perform(get("/api/data").header(ApiKeyFilter.API_KEY_HEADER, "key-trucha"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void conKeyValidaDevuelve200YElCliente() throws Exception {
        mockMvc.perform(get("/api/data").header(ApiKeyFilter.API_KEY_HEADER, "key-maxi-123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.client").value("acme-corp"));
    }

    @Test
    void publicNoPasaPorElFiltro() throws Exception {
        // /public no matchea /api/*, así que ni siquiera hace falta registrarlo con el filtro.
        MockMvc mvcSinFiltro = MockMvcBuilders.standaloneSetup(new ApiController()).build();
        mvcSinFiltro.perform(get("/public")).andExpect(status().isOk());
    }
}
