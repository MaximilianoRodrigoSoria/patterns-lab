package com.ar.laboratory.oauth2;

import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Store en memoria de clientes registrados ({@code client_id -> client_secret}) para el flujo
 * {@code client_credentials}. En producción sería una tabla / servicio de identidad, con el
 * secreto hasheado (nunca en texto plano) y rotación de credenciales.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Component
public class ClientStore {

    private final Map<String, String> clients = Map.of(
            "demo-client", "demo-secret",
            "otro-cliente", "otro-secreto"
    );

    /**
     * Valida que el {@code clientId} exista y que el {@code clientSecret} coincida.
     */
    public boolean isValid(String clientId, String clientSecret) {
        if (clientId == null || clientSecret == null) {
            return false;
        }
        return clientSecret.equals(clients.get(clientId));
    }
}
