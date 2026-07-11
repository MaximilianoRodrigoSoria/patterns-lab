package com.ar.laboratory.apigateway.gateway;

import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.util.concurrent.atomic.AtomicBoolean;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifica el enrutamiento (RouteTable) y la autenticación de borde (ApiKeyFilter) sin
 * levantar HTTP real.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
class GatewayUnitTest {

    private final RouteTable routes = new RouteTable("http://svc");

    @Test
    void reescribeElPathPublicoAlServicioDestino() {
        assertThat(routes.resolve("/api/users/5")).contains("http://svc/internal/users/5");
        assertThat(routes.resolve("/api/orders")).contains("http://svc/internal/orders");
        assertThat(routes.resolve("/api/desconocido")).isEmpty();
    }

    @Test
    void rechazaSinApiKeyYPermiteConLaClaveCorrecta() throws Exception {
        ApiKeyFilter filter = new ApiKeyFilter("demo-key");

        // sin key -> 401 y no llega al chain
        MockHttpServletRequest reqNoKey = new MockHttpServletRequest("GET", "/api/users/5");
        MockHttpServletResponse resNoKey = new MockHttpServletResponse();
        AtomicBoolean passed = new AtomicBoolean(false);
        FilterChain chain = (a, b) -> passed.set(true);
        filter.doFilter(reqNoKey, resNoKey, chain);
        assertThat(resNoKey.getStatus()).isEqualTo(401);
        assertThat(passed.get()).isFalse();

        // con key -> pasa
        MockHttpServletRequest reqKey = new MockHttpServletRequest("GET", "/api/users/5");
        reqKey.addHeader("X-Api-Key", "demo-key");
        MockHttpServletResponse resKey = new MockHttpServletResponse();
        AtomicBoolean passed2 = new AtomicBoolean(false);
        filter.doFilter(reqKey, resKey, (a, b) -> passed2.set(true));
        assertThat(passed2.get()).isTrue();
    }
}
