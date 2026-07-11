package com.ar.laboratory.jwt;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifica el ciclo de vida completo del JWT emitido/verificado a mano por
 * {@link JwtService}: roundtrip válido, detección de manipulación (firma) y
 * rechazo por expiración.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
class JwtServiceTest {

    private final JwtService jwtService = new JwtService();

    @Test
    void issueYVerify_roundtrip_devuelveLosClaimsOriginales() {
        String token = jwtService.issue("maxi", "USER", 60);

        Optional<JwtService.Claims> claims = jwtService.verify(token);

        assertThat(claims).isPresent();
        assertThat(claims.get().sub()).isEqualTo("maxi");
        assertThat(claims.get().role()).isEqualTo("USER");
        assertThat(claims.get().exp()).isGreaterThan(claims.get().iat());
    }

    @Test
    void verify_tokenConLaFirmaManipulada_esInvalido() {
        String token = jwtService.issue("maxi", "USER", 60);
        String[] parts = token.split("\.");
        // Cambiamos un carácter de la firma: el payload queda intacto, pero la
        // firma ya no coincide con HMAC(header.payload, secreto).
        String firmaAlterada = (parts[2].endsWith("A") ? "B" : "A") + parts[2].substring(1);
        String manipulado = parts[0] + "." + parts[1] + "." + firmaAlterada;

        Optional<JwtService.Claims> claims = jwtService.verify(manipulado);

        assertThat(claims).isEmpty();
    }

    @Test
    void verify_tokenExpirado_esInvalido() {
        // ttl negativo: la expiración queda en el pasado apenas se emite el token.
        String token = jwtService.issue("maxi", "USER", -60);

        Optional<JwtService.Claims> claims = jwtService.verify(token);

        assertThat(claims).isEmpty();
    }
}
