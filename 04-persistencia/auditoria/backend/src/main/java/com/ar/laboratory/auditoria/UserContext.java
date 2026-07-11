package com.ar.laboratory.auditoria;

/**
 * Contexto por-hilo con el usuario actual de la request. Lo puebla {@link UserContextFilter}
 * desde el header {@code X-User} y lo consume el {@link AuditorAware} de JPA Auditing.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
public final class UserContext {

    private static final ThreadLocal<String> CURRENT = new ThreadLocal<>();

    private UserContext() {
    }

    public static void set(String user) {
        CURRENT.set(user);
    }

    public static String get() {
        return CURRENT.get();
    }

    public static void clear() {
        CURRENT.remove();
    }
}
