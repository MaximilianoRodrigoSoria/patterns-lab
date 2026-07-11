package com.ar.laboratory.keycloak;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Test unitario y self-contained del converter de roles: construye un {@link Jwt} a mano (sin
 * levantar contexto de Spring ni conectarse a un issuer real) con un claim
 * {@code realm_access.roles} y verifica que produce las authorities {@code ROLE_USER} y
 * {@code ROLE_ADMIN}.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
class KeycloakRealmRoleConverterTest {

    private final KeycloakRealmRoleConverter converter = new KeycloakRealmRoleConverter();

    @Test
    void mapeaRolesDeRealmAccessAAuthoritiesConPrefijoRole() {
        Jwt jwt = Jwt.withTokenValue("token-de-prueba")
                .header("alg", "RS256")
                .claim("sub", "user-123")
                .claim("preferred_username", "maxi")
                .claim("realm_access", Map.of("roles", List.of("USER", "ADMIN")))
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(300))
                .build();

        Collection<GrantedAuthority> authorities = converter.convert(jwt);

        assertThat(authorities)
                .extracting(GrantedAuthority::getAuthority)
                .containsExactlyInAnyOrder("ROLE_USER", "ROLE_ADMIN");
    }

    @Test
    void sinClaimRealmAccessDevuelveColeccionVacia() {
        Jwt jwt = Jwt.withTokenValue("token-sin-roles")
                .header("alg", "RS256")
                .claim("sub", "user-456")
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(300))
                .build();

        Collection<GrantedAuthority> authorities = converter.convert(jwt);

        assertThat(authorities).isEmpty();
    }
}
