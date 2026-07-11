package com.ar.laboratory.oauth2;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * "Authorization server" mínimo: emite JWT para el flujo {@code client_credentials}
 * (RFC 6749 §4.4), pensado para comunicación machine-to-machine (sin usuario ni navegador de por
 * medio) donde el propio cliente ES el titular de las credenciales.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@RestController
@RequestMapping("/oauth")
public class TokenController {

    private static final long TTL_SECONDS = 3600;
    private static final String GRANT_TYPE_CLIENT_CREDENTIALS = "client_credentials";

    private final ClientStore clientStore;
    private final JwtService jwtService;

    public TokenController(ClientStore clientStore, JwtService jwtService) {
        this.clientStore = clientStore;
        this.jwtService = jwtService;
    }

    @PostMapping("/token")
    public ResponseEntity<?> token(@RequestBody TokenRequest request) {
        if (request.grantType() == null || !request.grantType().equals(GRANT_TYPE_CLIENT_CREDENTIALS)) {
            return ResponseEntity.badRequest().body(new ErrorResponse(
                    "unsupported_grant_type",
                    "esta demo solo soporta grant_type=client_credentials"));
        }
        if (!clientStore.isValid(request.clientId(), request.clientSecret())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ErrorResponse(
                    "invalid_client",
                    "client_id / client_secret inválidos"));
        }

        // El "sub" del JWT es el client_id: es quien se autenticó, no un usuario humano.
        String accessToken = jwtService.issue(request.clientId(), TTL_SECONDS);
        return ResponseEntity.ok(new TokenResponse(accessToken, "Bearer", TTL_SECONDS));
    }
}
