package com.ar.laboratory.aopretry.shared;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marca un metodo para reintentarse automaticamente ante una excepcion.
 *
 * <pre>
 * &#64;Retryable(maxAttempts = 3, backoffMillis = 200)
 * public Receipt charge(String id) { ...puede fallar transitoriamente... }
 * </pre>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface Retryable {

    /** Cantidad total de intentos (incluye el primero). Por defecto 3. */
    int maxAttempts() default 3;

    /** Espera base entre intentos, en milisegundos. Crece linealmente por intento. */
    long backoffMillis() default 200;
}
