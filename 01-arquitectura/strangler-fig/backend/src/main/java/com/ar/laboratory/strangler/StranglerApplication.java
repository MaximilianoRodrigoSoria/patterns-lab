package com.ar.laboratory.strangler;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Demo del patrón Strangler Fig (higuera estranguladora).
 *
 * <p>Se migra un sistema legacy de forma incremental: una fachada enruta cada operación al
 * sistema viejo o al nuevo según un flag. A medida que se migran operaciones, más tráfico va
 * al nuevo, hasta que el legacy queda sin uso y se puede retirar — sin un "big bang".</p>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@SpringBootApplication
public class StranglerApplication {

    public static void main(String[] args) {
        SpringApplication.run(StranglerApplication.class, args);
    }
}
