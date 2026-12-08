package com.uade.e_commerce.Config;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.uade.e_commerce.security.JwtAuthenticationEntryPoint;
import com.uade.e_commerce.security.JwtAuthenticationFilter;
import com.uade.e_commerce.security.RestAccessDeniedHandler;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;
    private final RestAccessDeniedHandler restAccessDeniedHandler;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter,
                          JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint,
                          RestAccessDeniedHandler restAccessDeniedHandler) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        this.jwtAuthenticationEntryPoint = jwtAuthenticationEntryPoint;
        this.restAccessDeniedHandler = restAccessDeniedHandler;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();

        configuration.setAllowedOrigins(List.of(
            "http://localhost:5173",
            "http://127.0.0.1:5173"
        ));

        configuration.setAllowedMethods(List.of(
            "GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"
        ));

        configuration.setAllowedHeaders(List.of(
            "Authorization",
            "Content-Type",
            "X-XSRF-TOKEN"
        ));

        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source =
            new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", configuration);

        return source;
    }

    @Bean
    @Order(1)
    public SecurityFilterChain swaggerSecurityFilterChain(HttpSecurity http) throws Exception {
        return http
            .securityMatcher(
                "/swagger-ui.html",
                "/swagger-ui/**",
                "/v3/api-docs/**",
                "/v3/api-docs.yaml",
                "/swagger-resources/**",
                "/webjars/**"
            )
            .csrf(csrf -> csrf.spa())
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth.anyRequest().permitAll())
            .build();
    }

    @Bean
    @Order(2)
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http.csrf(csrf -> csrf.spa())
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                // PÚBLICOS
                .requestMatchers("/auth/registro", "/auth/login")
                    .permitAll()

                // PRODUCTOS
                .requestMatchers(HttpMethod.GET, "/api/productos/**")
                    .permitAll()
                .requestMatchers(HttpMethod.POST, "/api/productos/**")
                    .hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/productos/**")
                    .hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/productos/**")
                    .hasRole("ADMIN")

                // CATEGORÍAS
                .requestMatchers(HttpMethod.GET, "/api/categorias/**")
                    .permitAll()
                .requestMatchers(HttpMethod.POST, "/api/categorias/**")
                    .hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/categorias/**")
                    .hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/categorias/**")
                    .hasRole("ADMIN")

                // CARRITO
                .requestMatchers("/api/carrito/admin")
                    .hasRole("ADMIN")
                .requestMatchers(HttpMethod.GET, "/api/carrito/*")
                    .hasRole("ADMIN")
                .requestMatchers(HttpMethod.POST, "/api/carrito")
                    .hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/carrito/*")
                    .hasRole("ADMIN")
                .requestMatchers("/api/carrito/**")
                    .hasRole("CLIENTE")

                // PEDIDOS
                .requestMatchers(HttpMethod.POST, "/api/pedidos")
                    .hasRole("CLIENTE")
                .requestMatchers(HttpMethod.GET, "/api/pedidos/mis-pedidos")
                    .hasRole("CLIENTE")
                .requestMatchers(HttpMethod.GET, "/api/pedidos/*")
                    .hasAnyRole("CLIENTE", "ADMIN")
                .requestMatchers("/api/pedidos/**")
                    .hasRole("ADMIN")

                // USUARIOS
                .requestMatchers(HttpMethod.GET, "/usuarios/me")
                    .hasAnyRole("CLIENTE", "ADMIN")
                .requestMatchers("/usuarios/**")
                    .hasRole("ADMIN")

                // RESTO
                .anyRequest().authenticated()
            )
            .headers(headers -> headers
                .contentSecurityPolicy(csp -> csp.policyDirectives("default-src 'none'; frame-ancestors 'none'"))
            )
            .exceptionHandling(ex -> ex
                .authenticationEntryPoint(jwtAuthenticationEntryPoint)
                .accessDeniedHandler(restAccessDeniedHandler)
            )
            .addFilterBefore(
                jwtAuthenticationFilter,
                UsernamePasswordAuthenticationFilter.class
            )
            .build();
    }
}