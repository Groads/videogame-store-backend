

package com.tecnm.merida.videogame_store_backend.web.security;

import com.tecnm.merida.videogame_store_backend.persistence.crud.UsuarioCrudRepository;
import com.tecnm.merida.videogame_store_backend.persistence.entity.Usuario;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.security.web.SecurityFilterChain;

@Configuration
@Profile("dev")
public class DevSecurityConfig {

    @Bean
    public SecurityFilterChain devSecurityFilterChain(
            HttpSecurity http) throws Exception {

        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session
                        .sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )
                .authorizeHttpRequests(auth -> auth
                        .anyRequest().authenticated()
                )
                .httpBasic(Customizer.withDefaults());

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {

        return new BCryptPasswordEncoder(12);
    }

    @Bean
    public UserDetailsService userDetailsService(
            UsuarioCrudRepository usuarioCrudRepository) {

        return username -> {

            Usuario usuario = usuarioCrudRepository
                    .findByUsername(username)
                    .orElseThrow(() ->
                            new UsernameNotFoundException(
                                    "User not found"
                            )
                    );

            return User.withUsername(usuario.getUsername())
                    .password(usuario.getContrasena())
                    .roles(usuario.getRol())
                    .disabled(!Boolean.TRUE.equals(
                            usuario.getEstado()
                    ))
                    .build();
        };
    }

    @Bean
    public ApplicationRunner devAdminInitializer(
            UsuarioCrudRepository usuarioCrudRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.dev.seed-password:}")
            String seedPassword) {

        return args -> {

            if (seedPassword.isBlank()) {
                return;
            }

            if (!usuarioCrudRepository.existsByUsername("admin")) {

                Usuario admin = new Usuario();

                admin.setUsername("admin");
                admin.setNombre("Store Administrator");

                admin.setContrasena(
                        passwordEncoder.encode(seedPassword)
                );

                admin.setRol("ADMIN");
                admin.setEstado(true);

                usuarioCrudRepository.save(admin);
            }
        };
    }
}
