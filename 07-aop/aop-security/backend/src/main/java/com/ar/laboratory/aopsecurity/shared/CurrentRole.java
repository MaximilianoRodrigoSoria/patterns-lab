package com.ar.laboratory.aopsecurity.shared;

/**
 * Portador del rol del request actual, basado en un {@link ThreadLocal}.
 *
 * <p>Simula lo que en un sistema real haria el {@code SecurityContextHolder} de Spring
 * Security: guardar la identidad/rol del usuario autenticado de forma accesible durante
 * todo el procesamiento del request, sin pasarlo por parametro. El {@link RoleContextFilter}
 * lo puebla al inicio y lo limpia al final para no filtrar el valor a otro request del pool.</p>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
public final class CurrentRole {

    private static final ThreadLocal<String> HOLDER = new ThreadLocal<>();

    private CurrentRole() {
    }

    public static void set(String role) {
        HOLDER.set(role);
    }

    public static String get() {
        return HOLDER.get();
    }

    public static void clear() {
        HOLDER.remove();
    }
}
