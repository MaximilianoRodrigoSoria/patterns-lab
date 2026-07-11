package com.ar.laboratory.aopcache;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/**
 * Demo auto-contenida del patron AOP aplicado a cache de metodos.
 *
 * <p>La anotacion propia {@code @Cacheable} marca los metodos costosos; un {@code @Aspect}
 * con advice {@code @Around} guarda el resultado en un {@code ConcurrentHashMap} usando los
 * argumentos como clave. La segunda llamada con los mismos argumentos devuelve el valor
 * cacheado (cache hit) sin ejecutar el metodo, evitando el trabajo pesado (un sleep simulado).</p>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@SpringBootApplication
@ConfigurationPropertiesScan
public class AopCacheApplication {

    public static void main(String[] args) {
        SpringApplication.run(AopCacheApplication.class, args);
    }
}
