package com.ar.laboratory.aopmetrics.shared;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Propiedades del aspecto de metricas, enlazadas al prefijo {@code aop.metrics}.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@ConfigurationProperties(prefix = "aop.metrics")
public class MetricsProperties {

    /** Activa el aspecto. Si es false, el bean ni siquiera se registra. */
    private boolean enabled = false;

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }
}
