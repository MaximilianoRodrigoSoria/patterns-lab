package com.ar.laboratory.aopmetrics.shared;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marca un metodo para que el {@link TimedAspect} mida su duracion y cuente sus invocaciones.
 *
 * <pre>
 * &#64;Timed("fibonacci")
 * public long fib(int n) { ... }
 * </pre>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface Timed {

    /** Nombre de la metrica. Si se deja vacio, se usa Clase#metodo. */
    String value() default "";
}
