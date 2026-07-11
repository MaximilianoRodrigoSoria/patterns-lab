package com.ar.laboratory.aopsecurity;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Verifica que el aspecto de seguridad permite el endpoint publico, deja pasar al ADMIN
 * y corta con 403 al rol insuficiente o ausente, sin ningun {@code if} en el negocio.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@SpringBootTest(properties = {"aop.security.enabled=true"})
@AutoConfigureMockMvc
class RequiresRoleAspectTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void endpointPublicoRespondeATodos() throws Exception {
        mockMvc.perform(get("/api/v1/reports"))
                .andExpect(status().isOk());
    }

    @Test
    void adminConRolAdminEsPermitido() throws Exception {
        mockMvc.perform(post("/api/v1/admin/settings").header("X-Role", "ADMIN"))
                .andExpect(status().isOk());
    }

    @Test
    void adminConRolInsuficienteEs403() throws Exception {
        mockMvc.perform(post("/api/v1/admin/settings").header("X-Role", "USER"))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminSinRolEs403() throws Exception {
        mockMvc.perform(post("/api/v1/admin/settings"))
                .andExpect(status().isForbidden());
    }
}
