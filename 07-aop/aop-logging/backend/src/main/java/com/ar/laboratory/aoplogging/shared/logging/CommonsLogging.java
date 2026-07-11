package com.ar.laboratory.aoplogging.shared.logging;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marca un metodo para enriquecer la traza que emite el {@link CommonLoggingAspect}.
 *
 * <p>El aspecto commonLogging ya intercepta todos los metodos publicos del paquete base,
 * pero cuando un metodo lleva esta anotacion la traza suma metadatos de negocio
 * ({@code tag}, {@code type}, {@code path}) que facilitan filtrar en el agregador de logs.</p>
 *
 * <pre>
 * &#64;CommonsLogging(tag = "GREETING", type = "GET", path = "/api/v1/greetings")
 * public GreetingResponse greet(String name) { ... }
 * </pre>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface CommonsLogging {

    /** Etiqueta de negocio para agrupar/filtrar la traza (ej. "GREETING", "ORDER"). */
    String tag() default "";

    /** Tipo o verbo asociado a la operacion (ej. "GET", "POST", "COMMAND"). */
    String type() default "";

    /** Ruta o recurso logico asociado a la operacion (ej. "/api/v1/greetings"). */
    String path() default "";
}
