package com.ar.laboratory.springsecurity;

import java.security.Principal;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controller de demostración con tres endpoints que ilustran los tres niveles de protección
 * configurados en {@link SecurityConfig}: público, autenticado con rol USER y autenticado con
 * rol ADMIN.
 *
 * <p>Ninguno de los métodos valida nada "a mano": toda la decisión de quién puede entrar ya se
 * resolvió antes, en el {@code SecurityFilterChain}. Si la ejecución llega hasta acá, es porque
 * el request ya pasó la autenticación y la autorización correspondientes.</p>
 *
 * <p>Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 -
 * https://www.linkedin.com/in/soriamaximilianorodrigo/</p>
 */
@RestController
public class DemoController {

    /** Endpoint abierto: no requiere autenticación (permitAll en la filter chain). */
    @GetMapping("/public")
    public String publicEndpoint() {
        return "Endpoint público: no hace falta autenticarse para ver esto.";
    }

    /** Endpoint que exige ROLE_USER. El principal autenticado se inyecta por Spring MVC. */
    @GetMapping("/user")
    public String userEndpoint(Principal principal) {
        return "Hola " + principal.getName() + ", tenés ROLE_USER y podés ver este contenido.";
    }

    /** Endpoint que exige ROLE_ADMIN. */
    @GetMapping("/admin")
    public String adminEndpoint(Principal principal) {
        return "Hola " + principal.getName() + ", tenés ROLE_ADMIN y podés ver este contenido.";
    }
}
