package com.ar.laboratory.keycloak;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Endpoints de demostración: uno público y uno privado protegido por rol.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@RestController
public class ApiController {

    /**
     * Endpoint abierto: no requiere token. Sirve para comprobar que el backend está arriba sin
     * pasar por Keycloak.
     */
    @GetMapping("/api/public")
    public Map<String, Object> publico() {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("mensaje", "Este endpoint es publico: no requiere autenticacion.");
        body.put("autenticado", false);
        return body;
    }

    /**
     * Endpoint protegido: exige un JWT válido emitido por el realm de Keycloak Y el rol
     * {@code USER} (mapeado por {@link KeycloakRealmRoleConverter} desde
     * {@code realm_access.roles}). Devuelve datos derivados de los claims del token, sin
     * necesidad de consultar ninguna base de usuarios local.
     */
    @GetMapping("/api/private")
    @PreAuthorize("hasRole('USER')")
    public Map<String, Object> privado(@AuthenticationPrincipal Jwt jwt) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("mensaje", "Acceso concedido: token valido con rol USER.");
        body.put("usuario", jwt.getClaimAsString("preferred_username"));
        body.put("subject", jwt.getSubject());
        body.put("issuer", jwt.getIssuer() != null ? jwt.getIssuer().toString() : null);
        Map<String, Object> realmAccess = jwt.getClaimAsMap("realm_access");
        Object roles = realmAccess != null ? realmAccess.getOrDefault("roles", List.of()) : List.of();
        body.put("roles", roles);
        return body;
    }
}
