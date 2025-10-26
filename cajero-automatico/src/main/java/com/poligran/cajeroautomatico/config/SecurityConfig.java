package com.poligran.cajeroautomatico.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable()) // Deshabilitar CSRF para desarrollo
            .authorizeHttpRequests(authz -> authz
                // Permitir acceso público a estas rutas WEB
                .requestMatchers("/", "/login", "/cancelar").permitAll()
                .requestMatchers("/static/**", "/css/**", "/js/**").permitAll()
                
                // Permitir acceso público a estos endpoints API
                .requestMatchers("/api/login", "/api/cajero/disponibilidad", "/api/debug/**").permitAll()
                
                // Permitir acceso a la consola H2
                .requestMatchers("/h2-console/**").permitAll()
                
                // El resto requiere autenticación
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .permitAll()
            )
            .logout(logout -> logout.permitAll())
            .httpBasic(org.springframework.security.config.Customizer.withDefaults())
            .headers(headers -> headers.frameOptions().disable()); // Permitir frames para H2

        return http.build();
    }
}