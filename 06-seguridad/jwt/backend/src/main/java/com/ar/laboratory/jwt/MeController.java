package com.ar.laboratory.jwt;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoint protegido: expone la identidad resuelta por {@link JwtAuthFilter}
 * (usuario y rol, guardados como atributos del request tras validar el Bearer
 * token). Si el filtro no se ejecutó con éxito, esta clase nunca llega a correr:
 * el filtro ya respondió 401 antes.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@RestController
public class MeController {

    @GetMapping("/me")
    public MeResponse me(HttpServletRequest request) {
        String user = (String) request.getAttribute(JwtAuthFilter.ATTR_USER);
        String role = (String) request.getAttribute(JwtAuthFilter.ATTR_ROLE);
        return new MeResponse(user, role);
    }
}
