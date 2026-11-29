
package com.tecnm.merida.videogame_store_backend;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@OpenAPIDefinition(
		info = @Info(
				title = "Video Game Store API",
				version = "1.0.0",
				description = """
                        REST API for video game store management.

                        Provides category, product, client, user
                        and master-detail sales management.

                        Authentication is based on JWT with
                        ADMIN and SELLER roles.
                        """
		)
)
@SecurityScheme(
		name = "bearerAuth",
		type = SecuritySchemeType.HTTP,
		scheme = "bearer",
		bearerFormat = "JWT",
		description = "Enter the JWT obtained from POST /auth/login"
)
public class VideogameStoreBackendApplication {

	public static void main(String[] args) {

		SpringApplication.run(
				VideogameStoreBackendApplication.class,
				args
		);
	}
}
