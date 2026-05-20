package com.vejate.vejate_backend.config;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;

    public SecurityConfig(JwtAuthFilter jwtAuthFilter) {
        this.jwtAuthFilter = jwtAuthFilter;
    }

    // =========================
    // 🔐 PASSWORD ENCODER
    // =========================
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // =========================
    // 🔐 AUTH MANAGER
    // =========================
    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    // =========================
    // 🔥 SECURITY FILTER CHAIN
    // =========================
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        http
            // 🌐 CORS
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))

            // ❌ CSRF OFF (JWT)
            .csrf(csrf -> csrf.disable())

            // 🔒 Stateless API
            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )

            // 🔐 AUTH RULES
            .authorizeHttpRequests(auth -> auth

                // 🔓 login / register
                .requestMatchers("/api/usuarios","/api/auth/**").permitAll()

                

                // 🔐 recarga exige login
                  .requestMatchers("/api/recarga").authenticated()
               .requestMatchers("/api/recarga/**").authenticated()//.hasAnyRole("ADMIN", "CLIENTE")

                .requestMatchers(HttpMethod.PUT, "/api/usuarios/id/saldo").hasRole("ADMIN")
               // 🔓 OPTIONS (CORS preflight)
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                // 🔐 tudo o resto protegido
                .anyRequest().authenticated()
            )

            // 🔥 JWT FILTER (OBRIGATÓRIO)
            .addFilterBefore(jwtAuthFilter,
                    UsernamePasswordAuthenticationFilter.class
            );

        return http.build();
    }

    // =========================
    // 🌐 CORS CONFIG (FINAL)
    // =========================
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration config = new CorsConfiguration();

        // 🔥 FRONTENDS PERMITIDOS
        config.setAllowedOriginPatterns(List.of(
            "http://localhost:4200",
    
            "https://www.vejate.com"
        ));

        // 🔥 MÉTODOS
        config.setAllowedMethods(List.of(
            "GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"
        ));

        // 🔥 HEADERS
        config.setAllowedHeaders(List.of(
            "Authorization",
            "Content-Type",
            "Accept"
        ));

        // 🔥 expõe token se precisar
        config.setExposedHeaders(List.of("Authorization"));

        // 🔥 importante p/ JWT
        config.setAllowCredentials(true);

        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", config);

        return source;
    }
}