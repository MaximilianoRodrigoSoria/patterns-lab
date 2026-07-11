package com.ar.laboratory.springsecurity;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Tests de integración de la cadena de seguridad, ejercitados a través de {@link MockMvc} con
 * el soporte de {@code spring-security-test}.
 *
 * <p>Verifican los tres niveles de protección configurados en {@link SecurityConfig}:</p>
 * <ul>
 *   <li>{@code /public} es accesible sin autenticarse.</li>
 *   <li>{@code /user} exige autenticación y, además, {@code ROLE_USER}.</li>
 *   <li>{@code /admin} exige autenticación y, además, {@code ROLE_ADMIN} (un usuario con
 *       {@code ROLE_USER} no alcanza y recibe 403, no 401: está autenticado, pero no
 *       autorizado).</li>
 * </ul>
 *
 * <p>Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 -
 * https://www.linkedin.com/in/soriamaximilianorodrigo/</p>
 */
@SpringBootTest
@AutoConfigureMockMvc
class DemoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void publicEndpointNoRequiereAutenticacion() throws Exception {
        mockMvc.perform(get("/public"))
                .andExpect(status().isOk());
    }

    @Test
    void userEndpointSinCredencialesDevuelve401() throws Exception {
        mockMvc.perform(get("/user"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void userEndpointConUsuarioUserDevuelve200() throws Exception {
        mockMvc.perform(get("/user").with(httpBasic("user", "user")))
                .andExpect(status().isOk());
    }

    @Test
    void adminEndpointConUsuarioUserDevuelve403() throws Exception {
        mockMvc.perform(get("/admin").with(httpBasic("user", "user")))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminEndpointConUsuarioAdminDevuelve200() throws Exception {
        mockMvc.perform(get("/admin").with(httpBasic("admin", "admin")))
                .andExpect(status().isOk());
    }
}
