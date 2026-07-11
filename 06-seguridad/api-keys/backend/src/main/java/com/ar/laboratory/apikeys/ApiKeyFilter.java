package com.ar.laboratory.apikeys;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Optional;

/**
 * Filtro que exige el header {@code X-API-Key} en toda petición que le llegue (se registra solo
 * para {@code /api/*}, ver {@link FilterConfig}). Si falta la key o no está en el
 * {@link ApiKeyStore}, corta la cadena y responde {@code 401} con un JSON de error. Si la key es
 * válida, guarda el cliente resuelto como atributo del request (para que el controller no tenga
 * que volver a consultar el store) y deja seguir la cadena de filtros.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
public class ApiKeyFilter extends OncePerRequestFilter {

    /** Header estándar de facto para transportar la API Key. */
    public static final String API_KEY_HEADER = "X-API-Key";

    /** Nombre del atributo donde queda el cliente resuelto, disponible para el controller. */
    public static final String CLIENT_ATTRIBUTE = "apiKeyClient";

    private final ApiKeyStore store;

    public ApiKeyFilter(ApiKeyStore store) {
        this.store = store;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                     FilterChain filterChain) throws ServletException, IOException {
        String key = request.getHeader(API_KEY_HEADER);
        Optional<ApiKeyStore.ApiKeyInfo> info = store.resolve(key);

        if (info.isEmpty()) {
            // Sin key o key inexistente en el store: no seguimos, respondemos 401 directo.
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");
            response.getWriter().write("{\"error\":\"invalid or missing API key\"}");
            return;
        }

        // Key válida: dejamos el cliente disponible para el resto de la cadena y el controller.
        request.setAttribute(CLIENT_ATTRIBUTE, info.get().client());
        filterChain.doFilter(request, response);
    }
}
