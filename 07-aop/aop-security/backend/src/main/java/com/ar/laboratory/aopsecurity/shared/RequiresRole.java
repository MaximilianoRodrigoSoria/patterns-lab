package com.ar.laboratory.aopsecurity.shared;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Exige que el rol actual sea (al menos) el indicado para poder ejecutar el metodo.
 *
 * <p>Es una anotacion de negocio: no contiene logica. El {@link RequiresRoleAspect}
 * la lee y decide si deja pasar o corta con 403. Aplicar seguridad de forma
 * <em>declarativa</em> (una anotacion) en vez de <em>imperativa</em> (un {@code if} en
 * cada metodo) es el corazon del patron AOP.</p>
 *
 * <pre>
 * &#64;RequiresRole("ADMIN")
 * public Settings updateSettings(...) { ... }
 * </pre>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.METHOD, ElementType.TYPE})
public @interface RequiresRole {

    /** Rol requerido para ejecutar el metodo (ej. "ADMIN", "USER"). */
    String value();
}
