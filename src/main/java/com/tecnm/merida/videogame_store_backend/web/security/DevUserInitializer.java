
package com.tecnm.merida.videogame_store_backend.web.security;

import com.tecnm.merida.videogame_store_backend.persistence.crud.UsuarioCrudRepository;
import com.tecnm.merida.videogame_store_backend.persistence.entity.Usuario;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.nio.charset.StandardCharsets;

@Configuration
@Profile("dev")
public class DevUserInitializer {

    @Bean
    public ApplicationRunner devAdminInitializer(
            UsuarioCrudRepository usuarioCrudRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.dev.seed-password:}")
            String seedPassword) {

        return args -> {

            if (usuarioCrudRepository
                    .existsByUsername("admin")
                    || seedPassword.isBlank()) {

                return;
            }

            if (seedPassword.length() < 12
                    || seedPassword.getBytes(
                    StandardCharsets.UTF_8
            ).length > 72) {

                throw new IllegalStateException(
                        "Invalid administrator seed password"
                );
            }

            Usuario admin = new Usuario();

            admin.setUsername("admin");
            admin.setNombre("Store Administrator");
            admin.setRol("ADMIN");
            admin.setEstado(true);

            admin.setContrasena(
                    passwordEncoder.encode(seedPassword)
            );

            usuarioCrudRepository.save(admin);
        };
    }
}
