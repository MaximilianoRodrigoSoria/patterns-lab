package com.ar.laboratory.apigateway.gateway;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

/**
 * Reverse proxy del gateway: recibe cualquier request bajo /api/**, resuelve el destino con
 * la {@link RouteTable} y lo reenvía al servicio interno, devolviendo su respuesta.
 *
 * <p>Solo maneja GET para mantener la demo simple; la idea del enrutamiento es la misma para
 * cualquier método.</p>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@RestController
public class GatewayController {

    private static final Logger log = LoggerFactory.getLogger(GatewayController.class);

    private final RouteTable routes;
    private final RestClient client;

    public GatewayController(RouteTable routes, RestClient client) {
        this.routes = routes;
        this.client = client;
    }

    @GetMapping("/api/**")
    public ResponseEntity<String> proxy(HttpServletRequest request) {
        String path = request.getRequestURI();
        String query = request.getQueryString();

        return routes.resolve(path)
                .map(target -> {
                    String uri = query != null ? target + "?" + query : target;
                    log.info("Gateway: {} -> {}", path, uri);
                    return client.get().uri(uri).retrieve().toEntity(String.class);
                })
                .orElseGet(() -> ResponseEntity.status(404).body("{\"error\":\"ruta no encontrada en el gateway\"}"));
    }
}
