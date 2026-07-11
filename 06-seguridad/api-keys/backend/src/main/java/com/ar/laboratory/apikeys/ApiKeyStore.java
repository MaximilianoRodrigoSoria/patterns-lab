package com.ar.laboratory.apikeys;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;

/**
 * Store de API Keys en memoria: simula lo que en un caso real sería una tabla en base de datos
 * (o un servicio de gestión de credenciales), donde cada key está asociada a un cliente y a un
 * rol. En producción las keys nunca se guardan ni comparan en texto plano: se guarda un hash
 * (por ejemplo SHA-256) y se compara el hash de la key recibida, igual que con contraseñas.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Component
public class ApiKeyStore {

    /** key -> (cliente, rol). En memoria solo para la demo. */
    private final Map<String, ApiKeyInfo> keys = Map.of(
            "key-maxi-123", new ApiKeyInfo("acme-corp", "USER"),
            "key-admin-999", new ApiKeyInfo("internal", "ADMIN")
    );

    /** Resuelve una API Key a su información de cliente/rol, si existe y está activa. */
    public Optional<ApiKeyInfo> resolve(String key) {
        if (key == null || key.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(keys.get(key));
    }

    /** Cliente y rol asociados a una API Key válida. */
    public record ApiKeyInfo(String client, String role) {
    }
}
