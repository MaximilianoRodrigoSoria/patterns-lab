package com.ar.laboratory.oauth2;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Respuesta de {@code POST /oauth/token}, con el formato estándar de OAuth2 (RFC 6749 §5.1):
 * {@code access_token}, {@code token_type} y {@code expires_in} (en segundos).
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
public record TokenResponse(
        @JsonProperty("access_token") String accessToken,
        @JsonProperty("token_type") String tokenType,
        @JsonProperty("expires_in") long expiresIn) {
}
