package com.ar.laboratory.aopretry.shared;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Propiedades del aspecto de reintentos, enlazadas al prefijo {@code aop.retry}.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@ConfigurationProperties(prefix = "aop.retry")
public class RetryProperties {

    /** Activa el aspecto. Si es false, el bean ni siquiera se registra. */
    private boolean enabled = false;

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }
}
