package com.ar.laboratory.springsecurity;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Configuración central de Spring Security para la demo.
 *
 * <p>Define dos beans clave:</p>
 * <ul>
 *   <li>{@code userDetailsService}: un almacén de usuarios <b>en memoria</b>
 *       ({@link InMemoryUserDetailsManager}), pensado solo para la demo. En un caso real esto
 *       sería una implementación de {@code UserDetailsService} respaldada por una base de
 *       datos.</li>
 *   <li>{@code securityFilterChain}: la cadena de filtros que decide, request por
 *       request, qué rutas son públicas, cuáles requieren autenticación y qué rol necesita cada
 *       una. El esquema de autenticación usado es <b>HTTP Basic</b>.</li>
 * </ul>
 *
 * <p>Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 -
 * https://www.linkedin.com/in/soriamaximilianorodrigo/</p>
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    /**
     * Codificador de contraseñas. Nunca se guardan contraseñas en texto plano, ni siquiera en
     * una demo en memoria: BCrypt es el estándar recomendado por Spring Security.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Usuarios "hardcodeados" en memoria, solo para esta demo didáctica:
     * <ul>
     *   <li>{@code user / user} con {@code ROLE_USER}.</li>
     *   <li>{@code admin / admin} con {@code ROLE_ADMIN}.</li>
     * </ul>
     * {@code InMemoryUserDetailsManager} implementa {@code UserDetailsService}: es lo que el
     * {@code AuthenticationManager} consulta para resolver credenciales y authorities.
     */
    @Bean
    public InMemoryUserDetailsManager userDetailsService(PasswordEncoder passwordEncoder) {
        UserDetails user = org.springframework.security.core.userdetails.User.builder()
                .username("user")
                .password(passwordEncoder.encode("user"))
                .roles("USER")
                .build();

        UserDetails admin = org.springframework.security.core.userdetails.User.builder()
                .username("admin")
                .password(passwordEncoder.encode("admin"))
                .roles("ADMIN")
                .build();

        return new InMemoryUserDetailsManager(user, admin);
    }

    /**
     * Cadena de filtros de seguridad: define, en orden, qué rutas son públicas y qué rol exige
     * cada una de las protegidas.
     *
     * <ul>
     *   <li>{@code /public} y el health check del actuator quedan abiertos ({@code permitAll}).</li>
     *   <li>{@code /user} exige {@code ROLE_USER} (lo cumplen tanto {@code user} como cualquier
     *       otro usuario con ese rol).</li>
     *   <li>{@code /admin} exige {@code ROLE_ADMIN}.</li>
     *   <li>Cualquier otra ruta no listada requiere, como mínimo, estar autenticado.</li>
     * </ul>
     *
     * <p>Se habilita {@code httpBasic} como mecanismo de autenticación y se deshabilita CSRF:
     * es una API REST sin estado servida vía Basic Auth, no un formulario con sesión de
     * navegador, así que la protección CSRF (pensada para cookies de sesión) no aplica acá.</p>
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/public", "/actuator/health").permitAll()
                        .requestMatchers("/user").hasRole("USER")
                        .requestMatchers("/admin").hasRole("ADMIN")
                        .anyRequest().authenticated())
                .httpBasic(Customizer.withDefaults());

        return http.build();
    }
}
