package com.ar.laboratory.oauth2;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.Optional;

/**
 * "Resource server" mínimo: expone un recurso protegido que exige un JWT válido en el header
 * {@code Authorization: Bearer <token>}. Valida firma y expiración delegando en
 * {@link JwtService#verify(String)} — no vuelve a golpear al authorization server (JWT
 * autocontenido, esa es la gracia frente a un token opaco).
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@RestController
@RequestMapping("/api")
public class ResourceController {

    private static final String BEARER_PREFIX = "Bearer ";

    private final JwtService jwtService;

    public ResourceController(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @GetMapping("/resource")
    public ResponseEntity<?> resource(
            @RequestHeader(value = "Authorization", required = false) String authorization) {

        if (authorization == null || !authorization.startsWith(BEARER_PREFIX)) {
            return unauthorized("missing_token", "falta el header Authorization: Bearer <token>");
        }

        String token = authorization.substring(BEARER_PREFIX.length());
        Optional<String> subject = jwtService.verify(token);
        if (subject.isEmpty()) {
            return unauthorized("invalid_token", "token inválido, manipulado o expirado");
        }

        return ResponseEntity.ok(Map.of(
                "resource", "secret-data",
                "client", subject.get()
        ));
    }

    private ResponseEntity<ErrorResponse> unauthorized(String error, String description) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ErrorResponse(error, description));
    }
}
