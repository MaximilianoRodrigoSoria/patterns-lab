package com.ar.laboratory.aoplogging.example;

import com.ar.laboratory.aoplogging.shared.logging.CommonsLogging;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * API REST de demostracion.
 *
 * <ul>
 *   <li>GET /api/v1/greetings?name=Maxi  -> caso feliz: dispara REQUEST + RESPONSE.</li>
 *   <li>GET /api/v1/greetings/boom       -> fuerza un error: dispara REQUEST + EXCEPTION.</li>
 * </ul>
 *
 * Ninguno de estos metodos escribe logs manualmente; el commonLogging lo hace por AOP.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@RestController
public class GreetingController {

    private final GreetingService greetingService;

    public GreetingController(GreetingService greetingService) {
        this.greetingService = greetingService;
    }

    @GetMapping("/api/v1/greetings")
    @CommonsLogging(tag = "GREETING", type = "GET", path = "/api/v1/greetings")
    public GreetingResponse greet(@RequestParam(defaultValue = "mundo") String name) {
        return greetingService.greet(name);
    }

    @GetMapping("/api/v1/greetings/boom")
    @CommonsLogging(tag = "GREETING", type = "GET", path = "/api/v1/greetings/boom")
    public GreetingResponse boom() {
        // Pasamos vacio a proposito para provocar la excepcion y ver el evento EXCEPTION.
        return greetingService.greet("");
    }
}
