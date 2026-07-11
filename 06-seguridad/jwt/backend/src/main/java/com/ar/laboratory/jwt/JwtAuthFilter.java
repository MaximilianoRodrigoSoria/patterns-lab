package com.ar.laboratory.jwt;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Optional;

/**
 * Filtro que protege {@code /me}: exige un header {@code Authorization: Bearer <jwt>}
 * válido (firma correcta y no expirado). Si falta o es inválido responde 401 sin
 * llegar al controller; si es válido, deja el usuario y el rol como atributos del
 * request para que {@link MeController} los lea.
 *
 * <p>Deliberadamente <strong>no</strong> es un {@code @Component}: si lo fuera,
 * Spring Boot lo autoregistraría como filtro de servlet para TODA la aplicación
 * (incluido {@code /login}, que debe quedar público). En su lugar, {@link FilterConfig}
 * lo da de alta a mano con un {@code FilterRegistrationBean} mapeado solo a
 * {@code /me}.</p>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
public class JwtAuthFilter extends OncePerRequestFilter {

    /** Atributo del request donde queda el {@code sub} (usuario) del JWT validado. */
    public static final String ATTR_USER = "jwt.user";

    /** Atributo del request donde queda el {@code role} del JWT validado. */
    public static final String ATTR_ROLE = "jwt.role";

    private static final String BEARER_PREFIX = "Bearer ";

    private final JwtService jwtService;

    public JwtAuthFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                     FilterChain filterChain) throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith(BEARER_PREFIX)) {
            unauthorized(response, "Falta el header Authorization: Bearer <token>");
            return;
        }

        String token = header.substring(BEARER_PREFIX.length()).trim();
        Optional<JwtService.Claims> claims = jwtService.verify(token);
        if (claims.isEmpty()) {
            unauthorized(response, "Token inválido o expirado");
            return;
        }

        request.setAttribute(ATTR_USER, claims.get().sub());
        request.setAttribute(ATTR_ROLE, claims.get().role());
        filterChain.doFilter(request, response);
    }

    private void unauthorized(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json");
        response.getWriter().write("{\"error\":\"" + message + "\"}");
    }
}
