package com.ar.laboratory.apigateway.gateway;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Tabla de rutas del gateway: mapea un prefijo público a la URL del servicio de destino.
 * Es el corazón del enrutamiento: "/api/users/5" se reescribe a la URL del servicio users.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Component
public class RouteTable {

    private final Map<String, String> routes = new LinkedHashMap<>();

    public RouteTable(@Value("${gateway.self-base-url:http://localhost:8080}") String base) {
        // prefijo público  ->  base del servicio destino
        routes.put("/api/users", base + "/internal/users");
        routes.put("/api/orders", base + "/internal/orders");
    }

    /** Reescribe el path público al destino, o vacío si ninguna ruta matchea. */
    public Optional<String> resolve(String publicPath) {
        for (Map.Entry<String, String> e : routes.entrySet()) {
            if (publicPath.equals(e.getKey()) || publicPath.startsWith(e.getKey() + "/")) {
                String rest = publicPath.substring(e.getKey().length());
                return Optional.of(e.getValue() + rest);
            }
        }
        return Optional.empty();
    }

    public Map<String, String> routes() {
        return Map.copyOf(routes);
    }
}
