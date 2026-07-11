package com.ar.laboratory.aopsecurity.shared;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Filtro que resuelve el rol del request desde el header {@code X-Role} y lo publica
 * en {@link CurrentRole} (ThreadLocal). Simula el paso de autenticacion que, en
 * produccion, extraeria el rol de un JWT o de la sesion.
 *
 * <p>Limpia el ThreadLocal en el {@code finally} para no contaminar el siguiente request
 * que reutilice el mismo hilo del pool de Tomcat.</p>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Component
@Order(1)
public class RoleContextFilter extends OncePerRequestFilter {

    private final SecurityProperties props;

    public RoleContextFilter(SecurityProperties props) {
        this.props = props;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        try {
            String role = request.getHeader("X-Role");
            CurrentRole.set(role != null && !role.isBlank() ? role.trim().toUpperCase() : props.getDefaultRole());
            filterChain.doFilter(request, response);
        } finally {
            CurrentRole.clear();
        }
    }
}
