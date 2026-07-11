package com.ar.laboratory.keycloak;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Configuración de seguridad del <i>Resource Server</i>.
 *
 * <p>{@code /api/public} queda abierto ({@code permitAll}); {@code /api/private} exige un JWT
 * válido y, además, el rol {@code USER} (verificado a nivel de método con
 * {@code @PreAuthorize} gracias a {@link EnableMethodSecurity}). La validación del token —firma
 * contra el JWKS del realm, issuer y expiración— la hace automáticamente
 * {@code oauth2ResourceServer().jwt()} usando el {@code issuer-uri} de {@code application.yml}.
 * El {@link #jwtAuthenticationConverter()} conecta el converter que traduce
 * {@code realm_access.roles} de Keycloak en authorities {@code ROLE_*}.</p>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/public").permitAll()
                        .requestMatchers("/actuator/health", "/actuator/health/**", "/actuator/info").permitAll()
                        .requestMatchers("/api/private").authenticated()
                        .anyRequest().authenticated())
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter())));
        return http.build();
    }

    /**
     * Arma el {@link JwtAuthenticationConverter} de Spring con nuestro
     * {@link KeycloakRealmRoleConverter} para que las authorities del {@code Authentication}
     * incluyan los roles de realm de Keycloak con el prefijo {@code ROLE_}.
     */
    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(new KeycloakRealmRoleConverter());
        return converter;
    }
}
