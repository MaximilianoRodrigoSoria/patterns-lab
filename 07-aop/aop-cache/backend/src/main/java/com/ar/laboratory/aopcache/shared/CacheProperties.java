package com.ar.laboratory.aopcache.shared;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Propiedades del aspecto de cache, enlazadas al prefijo {@code aop.cache}.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@ConfigurationProperties(prefix = "aop.cache")
public class CacheProperties {

    /** Activa el aspecto. Si es false, el bean ni siquiera se registra. */
    private boolean enabled = false;

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }
}
