package com.ar.laboratory.aoplogging.shared.logging;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Propiedades de configuracion del commonLogging, enlazadas al prefijo {@code aop.logging}.
 *
 * <p>Permiten activar/desactivar el aspecto y decidir que eventos se registran sin tocar
 * el codigo: exactamente la promesa de AOP, comportamiento transversal parametrizable.</p>
 *
 * <pre>
 * aop:
 *   logging:
 *     enabled: true
 *     log-request: true
 *     log-response: true
 *     log-exception: true
 *     max-lines: 40
 * </pre>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@ConfigurationProperties(prefix = "aop.logging")
public class AopLoggingProperties {

    /** Activa el aspecto. Si es false, el bean ni siquiera se registra. */
    private boolean enabled = false;
    private boolean logRequest = true;
    private boolean logResponse = true;
    private boolean logException = true;
    /** Cantidad maxima de lineas de stacktrace a registrar en un EXCEPTION. */
    private int maxLines = 40;

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public boolean isLogRequest() {
        return logRequest;
    }

    public void setLogRequest(boolean logRequest) {
        this.logRequest = logRequest;
    }

    public boolean isLogResponse() {
        return logResponse;
    }

    public void setLogResponse(boolean logResponse) {
        this.logResponse = logResponse;
    }

    public boolean isLogException() {
        return logException;
    }

    public void setLogException(boolean logException) {
        this.logException = logException;
    }

    public int getMaxLines() {
        return maxLines;
    }

    public void setMaxLines(int maxLines) {
        this.maxLines = maxLines;
    }
}
