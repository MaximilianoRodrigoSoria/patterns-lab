package com.ar.laboratory.aopsecurity.shared;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Se lanza cuando el rol actual no cumple lo exigido por {@link RequiresRole}.
 *
 * <p>Anotada con {@code @ResponseStatus(FORBIDDEN)}, Spring MVC la traduce a un
 * HTTP 403 sin necesidad de un handler adicional.</p>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@ResponseStatus(HttpStatus.FORBIDDEN)
public class AccessDeniedException extends RuntimeException {

    public AccessDeniedException(String message) {
        super(message);
    }
}
