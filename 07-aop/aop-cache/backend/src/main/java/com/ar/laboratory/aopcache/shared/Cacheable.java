package com.ar.laboratory.aopcache.shared;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marca un metodo cuyo resultado puede cachearse por sus argumentos.
 *
 * <p>Anotacion propia (didactica, no la de Spring Cache) leida por {@link CachingAspect}.
 * El {@code namespace} permite agrupar entradas de distintos metodos bajo un mismo prefijo
 * de clave, util para invalidar o inspeccionar por dominio.</p>
 *
 * <pre>
 * &#64;Cacheable(namespace = "product")
 * public ProductResponse findById(long id) { ...costoso... }
 * </pre>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface Cacheable {

    /** Prefijo logico para la clave de cache (ej. "product"). Por defecto usa el nombre del metodo. */
    String namespace() default "";
}
