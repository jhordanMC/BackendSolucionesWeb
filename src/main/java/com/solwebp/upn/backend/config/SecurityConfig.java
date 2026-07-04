package com.solwebp.upn.backend.config;

import com.solwebp.upn.backend.util.AuditoriaContextFilter;
import com.solwebp.upn.backend.util.JwtFilter;
import com.solwebp.upn.backend.util.RateLimitFilter;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtFilter              jwtFilter;
    private final AuditoriaContextFilter auditoriaContextFilter;
    private final RateLimitFilter        rateLimitFilter;

    public SecurityConfig(JwtFilter jwtFilter,
                          AuditoriaContextFilter auditoriaContextFilter,
                          RateLimitFilter rateLimitFilter) {
        this.jwtFilter             = jwtFilter;
        this.auditoriaContextFilter = auditoriaContextFilter;
        this.rateLimitFilter       = rateLimitFilter;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Evita que Spring Boot registre JwtFilter como servlet filter adicional.
    // Debe ejecutarse SOLO dentro del chain de Spring Security (addFilterBefore).
    @Bean
    public FilterRegistrationBean<JwtFilter> jwtFilterRegistration(JwtFilter filter) {
        FilterRegistrationBean<JwtFilter> bean = new FilterRegistrationBean<>(filter);
        bean.setEnabled(false);
        return bean;
    }

    // Mismo motivo: AuditoriaContextFilter debe ir SOLO dentro del chain de
    // Spring Security, justo después de JwtFilter, no como servlet filter aparte.
    @Bean
    public FilterRegistrationBean<AuditoriaContextFilter> auditoriaContextFilterRegistration(
            AuditoriaContextFilter filter) {
        FilterRegistrationBean<AuditoriaContextFilter> bean = new FilterRegistrationBean<>(filter);
        bean.setEnabled(false);
        return bean;
    }

    @Bean
    public FilterRegistrationBean<RateLimitFilter> rateLimitFilterRegistration(RateLimitFilter filter) {
        FilterRegistrationBean<RateLimitFilter> bean = new FilterRegistrationBean<>(filter);
        bean.setEnabled(false);
        return bean;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )
            .exceptionHandling(ex -> ex
                .authenticationEntryPoint((req, res, e) ->
                    res.sendError(jakarta.servlet.http.HttpServletResponse.SC_UNAUTHORIZED, "No autenticado"))
            )
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(
                    "/api/v1/auth/registro",
                    "/api/v1/auth/login",
                    "/api/v1/auth/verificar",
                    "/api/v1/auth/reenviar",
                    "/api/v1/auth/recuperar",
                    "/api/v1/auth/validar-token",
                    "/api/v1/auth/reset-password"
                ).permitAll()
                .requestMatchers("/api/v1/admin/**").hasAuthority("Administrador")
                .anyRequest().authenticated()
            )
            // Orden: rate limit primero (rechaza antes de procesar nada),
            // luego JWT, luego auditoría.
            .addFilterBefore(rateLimitFilter, UsernamePasswordAuthenticationFilter.class)
            .addFilterBefore(jwtFilter, RateLimitFilter.class)
            .addFilterAfter(auditoriaContextFilter, JwtFilter.class);

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of("http://localhost:4200", "https://lemon-dune-01393290f.7.azurestaticapps.net"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type", "Accept"));
        config.setAllowCredentials(true);
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}