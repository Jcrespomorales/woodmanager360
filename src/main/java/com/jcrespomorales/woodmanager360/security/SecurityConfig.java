package com.jcrespomorales.woodmanager360.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;


@Configuration
public class SecurityConfig {

    /**
     * Configura la cadena de filtros de Spring Security para las peticiones HTTP.
     *
     * En esta configuración se desactiva CSRF y se permite el acceso
     * a todas las rutas sin autenticación.
     *
     * @param http objeto de configuración de seguridad HTTP
     * @return cadena de filtros de seguridad construida
     * @throws Exception si ocurre un error al construir la configuración
     */
    @Bean
    // Registra la cadena de filtros de Spring Security para las peticiones HTTP.
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
            // Desactiva CSRF (útil en APIs stateless o durante desarrollo).
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                // Permite todas las rutas sin autenticación.
                .anyRequest().permitAll()
            );

        // Construye y devuelve la configuración final de seguridad.
        return http.build();
    }
    
    /**
     * Configura el codificador de contraseñas.
     *
     * BCrypt permite almacenar contraseñas mediante
     * hashes seguros en lugar de texto plano.
     *
     * @return codificador BCrypt
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}