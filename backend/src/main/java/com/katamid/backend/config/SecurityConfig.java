package com.katamid.backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.http.HttpMethod;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import java.util.List;

@Configuration
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthFilter) {
        this.jwtAuthFilter = jwtAuthFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(cors -> cors.configurationSource(request -> {
                    CorsConfiguration configuration = new CorsConfiguration();
                    configuration.setAllowedOriginPatterns(List.of("*"));
                    configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
                    configuration.setAllowedHeaders(List.of("*"));
                    configuration.setExposedHeaders(List.of("X-Trace-Id"));
                    return configuration;
                }))
                .authorizeHttpRequests(auth -> auth
                        // Públicas
                        .requestMatchers("/api/v1/auth/**", "/swagger-ui/**", "/v3/api-docs/**").permitAll()
                        .requestMatchers("/actuator/health", "/actuator/health/**").permitAll()

                        // Rutas administrativas específicas antes del matcher general de evaluations.
                        .requestMatchers(HttpMethod.GET, "/api/v1/evaluations/podium",
                            "/api/v1/evaluations/podium/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/v1/assessments", "/api/v1/assessments/**")
                            .hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/v1/assessments", "/api/v1/assessments/**")
                            .hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PATCH, "/api/v1/assessments", "/api/v1/assessments/**")
                            .hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/assessments", "/api/v1/assessments/**")
                            .hasRole("ADMIN")

                        // Operaciones de candidato y lecturas compartidas.
                        .requestMatchers("/api/v1/evaluations/*/submit", "/api/v1/code-runner/run").hasRole("CANDIDATE")
                        .requestMatchers("/api/v1/evaluations/**").hasAnyRole("CANDIDATE", "ADMIN")
                        .requestMatchers("/api/v1/assessments/**").hasAnyRole("ADMIN", "CANDIDATE")

                        .anyRequest().authenticated()
                )
                .sessionManagement(sess -> sess.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    @Bean
    public org.springframework.security.crypto.password.PasswordEncoder passwordEncoder() {
        return new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder();
    }
}