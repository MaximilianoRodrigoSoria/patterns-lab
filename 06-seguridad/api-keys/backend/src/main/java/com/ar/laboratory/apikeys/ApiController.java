package com.ar.laboratory.apikeys;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * Endpoints de la demo:
 *
 * <pre>
 *   GET /public     abierto, sin autenticación.
 *   GET /api/data   protegido por {@link ApiKeyFilter}: si llega hasta acá, la key ya es válida.
 * </pre>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@RestController
public class ApiController {

    /** Abierto: no pasa por el filtro (no matchea /api/*). */
    @GetMapping("/public")
    public Map<String, String> publicEndpoint() {
        return Map.of("message", "Este endpoint es publico, no requiere API Key");
    }

    /**
     * Protegido: si se llega hasta acá es porque {@link ApiKeyFilter} ya validó el header
     * {@code X-API-Key} y dejó el cliente resuelto en el atributo {@link ApiKeyFilter#CLIENT_ATTRIBUTE}.
     */
    @GetMapping("/api/data")
    public Map<String, Object> protectedData(HttpServletRequest request) {
        String client = (String) request.getAttribute(ApiKeyFilter.CLIENT_ATTRIBUTE);
        return Map.of(
                "client", client,
                "data", List.of("dato-1", "dato-2", "dato-3")
        );
    }
}
