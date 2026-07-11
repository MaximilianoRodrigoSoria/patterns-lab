package com.ar.laboratory.oauth2;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifica el JWT HS256 armado a mano en {@link JwtService}: roundtrip issue/verify válido,
 * detección de manipulación (un char cambiado invalida la firma) y expiración.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
class JwtServiceTest {

    private final JwtService jwtService = new JwtService();

    @Test
    void roundtripIssueVerifyDevuelveElSubject() {
        String token = jwtService.issue("demo-client", 3600);

        assertThat(token).matches("^[A-Za-z0-9_-]+\\.[A-Za-z0-9_-]+\\.[A-Za-z0-9_-]+$"); // header.payload.firma
        assertThat(jwtService.verify(token)).contains("demo-client");
    }

    @Test
    void tokenManipuladoEsInvalido() {
        String token = jwtService.issue("demo-client", 3600);

        // Cambiamos un solo char del último tramo (la firma) para simular una manipulación.
        char[] chars = token.toCharArray();
        int lastIndex = chars.length - 1;
        chars[lastIndex] = chars[lastIndex] == 'a' ? 'b' : 'a';
        String tampered = new String(chars);

        assertThat(jwtService.verify(tampered)).isEmpty();
    }

    @Test
    void tokenConExpiracionPasadaEsInvalido() {
        String tokenYaExpirado = jwtService.issue("demo-client", -10); // exp quedó en el pasado

        assertThat(jwtService.verify(tokenYaExpirado)).isEmpty();
    }

    @Test
    void tokenMalFormadoEsInvalido() {
        assertThat(jwtService.verify("esto-no-es-un-jwt")).isEmpty();
        assertThat(jwtService.verify(null)).isEmpty();
    }
}
