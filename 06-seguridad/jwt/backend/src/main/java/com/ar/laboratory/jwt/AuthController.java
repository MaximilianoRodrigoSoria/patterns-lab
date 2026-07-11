package com.ar.laboratory.jwt;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoint de login: valida credenciales contra {@link UserStore} y, si son
 * correctas, emite un JWT HS256 (firmado a mano por {@link JwtService}) con el
 * usuario y su rol. {@code /login} queda fuera de {@link JwtAuthFilter} (que solo
 * protege {@code /me}), como corresponde a un endpoint público.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@RestController
public class AuthController {

    /** Vida del token: 15 minutos, típico de un access token de corta duración. */
    private static final long TOKEN_TTL_SECONDS = 15 * 60;

    private final UserStore userStore;
    private final JwtService jwtService;

    public AuthController(UserStore userStore, JwtService jwtService) {
        this.userStore = userStore;
        this.jwtService = jwtService;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        if (!userStore.isValid(request.username(), request.password())) {
            return ResponseEntity.status(401).body(new ErrorResponse("Credenciales inválidas"));
        }
        String role = userStore.roleOf(request.username());
        String token = jwtService.issue(request.username(), role, TOKEN_TTL_SECONDS);
        return ResponseEntity.ok(new LoginResponse(token));
    }
}
