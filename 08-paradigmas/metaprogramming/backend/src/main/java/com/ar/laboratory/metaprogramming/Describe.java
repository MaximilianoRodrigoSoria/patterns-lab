package com.ar.laboratory.metaprogramming;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Anotación <b>custom</b> que adjunta metadata legible por reflexión. {@code RetentionPolicy.RUNTIME}
 * es la clave: sin ella la anotación no existiría en el bytecode ejecutado y el introspector no
 * podría verla. Se puede aplicar a tipos, campos y métodos.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Retention(RetentionPolicy.RUNTIME)   // visible en runtime -> la lee reflection
@Target({ElementType.TYPE, ElementType.FIELD, ElementType.METHOD})
public @interface Describe {

    /** Texto descriptivo que el introspector expone en el "schema" generado. */
    String value();

    /** Marca opcional para campos sensibles: el introspector puede enmascararlos. */
    boolean sensitive() default false;
}
