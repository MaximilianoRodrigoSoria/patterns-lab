package com.ar.laboratory.jwt;

import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Store de usuarios "en memoria" a modo de demo: reemplaza a una base de datos real.
 *
 * <p>Guarda para cada usuario su password (texto plano, SOLO para el ejemplo — en un
 * sistema real iría hasheada con BCrypt/Argon2) y su rol, que termina viajando dentro
 * del claim {@code role} del JWT emitido en {@code POST /login}.</p>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Component
public class UserStore {

    private record Credentials(String password, String role) {
    }

    private final Map<String, Credentials> users = Map.of(
            "maxi", new Credentials("secret", "USER"),
            "admin", new Credentials("admin", "ADMIN")
    );

    /**
     * Valida que el usuario exista y que la password coincida.
     */
    public boolean isValid(String username, String password) {
        Credentials credentials = users.get(username);
        return credentials != null && credentials.password().equals(password);
    }

    /**
     * Rol del usuario, o {@code null} si no existe (no debería llamarse sin validar antes).
     */
    public String roleOf(String username) {
        Credentials credentials = users.get(username);
        return credentials == null ? null : credentials.role();
    }
}
