package com.ar.laboratory.oauth2;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Body de {@code POST /oauth/token}. Usamos {@code @JsonProperty} para mapear los nombres
 * snake_case del estándar OAuth2 (RFC 6749) a campos Java en camelCase.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
public record TokenRequest(
        @JsonProperty("client_id") String clientId,
        @JsonProperty("client_secret") String clientSecret,
        @JsonProperty("grant_type") String grantType) {
}
