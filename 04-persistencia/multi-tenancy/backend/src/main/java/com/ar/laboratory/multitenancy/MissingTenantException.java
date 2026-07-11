package com.ar.laboratory.multitenancy;

/**
 * No se recibió un tenant (header {@code X-Tenant-ID} ausente). Se traduce a HTTP 400.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
public class MissingTenantException extends RuntimeException {

    public MissingTenantException(String message) {
        super(message);
    }
}
