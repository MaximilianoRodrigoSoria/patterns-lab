package com.ar.laboratory.aopsecurity.shared;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Propiedades del aspecto de seguridad, enlazadas al prefijo {@code aop.security}.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@ConfigurationProperties(prefix = "aop.security")
public class SecurityProperties {

    /** Activa el aspecto. Si es false, el bean ni siquiera se registra. */
    private boolean enabled = false;

    /** Rol asumido cuando el request no trae header X-Role. */
    private String defaultRole = "GUEST";

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getDefaultRole() {
        return defaultRole;
    }

    public void setDefaultRole(String defaultRole) {
        this.defaultRole = defaultRole;
    }
}
