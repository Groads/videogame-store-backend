
package com.tecnm.merida.videogame_store_backend.web.security;

import com.tecnm.merida.videogame_store_backend.domain.service.VideogameUserDetailsService;
import com.tecnm.merida.videogame_store_backend.web.security.filter.JwtFilter;

import jakarta.servlet.DispatcherType;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            JwtUtil jwtUtil,
            VideogameUserDetailsService userDetailsService)
            throws Exception {

        JwtFilter jwtFilter = new JwtFilter(
                jwtUtil,
                userDetailsService
        );

        http
                .csrf(AbstractHttpConfigurer::disable)

                .httpBasic(AbstractHttpConfigurer::disable)

                .formLogin(AbstractHttpConfigurer::disable)

                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                .authorizeHttpRequests(auth -> auth

                        .dispatcherTypeMatchers(
                                DispatcherType.ERROR
                        ).permitAll()

                        // Public authentication endpoint
                        .requestMatchers(
                                HttpMethod.POST,
                                "/auth/login"
                        ).permitAll()

                        // Swagger documentation
                        .requestMatchers(
                                "/swagger-ui.html",
                                "/swagger-ui/**",
                                "/v3/api-docs",
                                "/v3/api-docs/**"
                        ).permitAll()

                        // User administration
                        .requestMatchers(
                                "/users",
                                "/users/**"
                        ).hasRole("ADMIN")

                        // Catalog queries
                        .requestMatchers(
                                HttpMethod.GET,
                                "/categories",
                                "/categories/**",
                                "/products",
                                "/products/**"
                        ).hasAnyRole("ADMIN", "SELLER")

                        // Client queries
                        .requestMatchers(
                                HttpMethod.GET,
                                "/clients",
                                "/clients/**"
                        ).hasAnyRole("ADMIN", "SELLER")

                        // Client registration
                        .requestMatchers(
                                HttpMethod.POST,
                                "/clients"
                        ).hasAnyRole("ADMIN", "SELLER")

                        // Client updates
                        .requestMatchers(
                                HttpMethod.PUT,
                                "/clients/**"
                        ).hasAnyRole("ADMIN", "SELLER")

                        // Remaining catalog operations
                        .requestMatchers(
                                "/categories",
                                "/categories/**",
                                "/products",
                                "/products/**",
                                "/clients",
                                "/clients/**"
                        ).hasRole("ADMIN")

                        // Sale queries
                        .requestMatchers(
                                HttpMethod.GET,
                                "/sales",
                                "/sales/**"
                        ).hasAnyRole("ADMIN", "SELLER")

                        // Sale registration
                        .requestMatchers(
                                HttpMethod.POST,
                                "/sales"
                        ).hasAnyRole("ADMIN", "SELLER")

                        // Deny unspecified operations
                        .anyRequest().denyAll()
                )

                .exceptionHandling(exception -> exception

                        .authenticationEntryPoint(
                                (request, response, e) -> {

                                    response.setStatus(
                                            HttpServletResponse
                                                    .SC_UNAUTHORIZED
                                    );

                                    response.setHeader(
                                            HttpHeaders.WWW_AUTHENTICATE,
                                            "Bearer"
                                    );

                                    response.setContentType(
                                            "application/json"
                                    );

                                    response.getWriter().write(
                                            "{\"status\":401,\"error\":\"Unauthorized\"}"
                                    );
                                }
                        )

                        .accessDeniedHandler(
                                (request, response, e) -> {

                                    response.setStatus(
                                            HttpServletResponse
                                                    .SC_FORBIDDEN
                                    );

                                    response.setContentType(
                                            "application/json"
                                    );

                                    response.getWriter().write(
                                            "{\"status\":403,\"error\":\"Forbidden\"}"
                                    );
                                }
                        )
                )

                .addFilterBefore(
                        jwtFilter,
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {

        return new BCryptPasswordEncoder(12);
    }

    @Bean
    public AuthenticationManager authenticationManager(
            VideogameUserDetailsService userDetailsService,
            PasswordEncoder passwordEncoder) {

        DaoAuthenticationProvider authenticationProvider =
                new DaoAuthenticationProvider(
                        userDetailsService
                );

        authenticationProvider.setPasswordEncoder(
                passwordEncoder
        );

        return new ProviderManager(
                authenticationProvider
        );
    }
}
