package com.ar.laboratory.oauth2;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Error estilo OAuth2 (RFC 6749 §5.2): un código corto ({@code error}) y una descripción legible
 * ({@code error_description}). Se usa tanto en {@code /oauth/token} como en {@code /api/resource}.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
public record ErrorResponse(String error, @JsonProperty("error_description") String errorDescription) {
}
