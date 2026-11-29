
package com.tecnm.merida.videogame_store_backend.web.security;

import com.tecnm.merida.videogame_store_backend.domain.dto.ApiError;

import io.swagger.v3.core.converter.ModelConverters;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.responses.ApiResponse;

import org.springdoc.core.customizers.OpenApiCustomizer;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiErrorConfig {

    @Bean
    public OpenApiCustomizer errorResponseCustomizer() {

        return openApi -> {

            if (openApi.getComponents() == null) {

                openApi.setComponents(new Components());
            }

            ModelConverters.getInstance()
                    .read(ApiError.class)
                    .forEach((name, schema) ->
                            openApi.getComponents()
                                    .addSchemas(name, schema)
                    );

            if (openApi.getPaths() == null) {
                return;
            }

            openApi.getPaths().values().forEach(pathItem ->

                    pathItem.readOperations().forEach(operation -> {

                        if (operation.getResponses() == null) {
                            return;
                        }

                        operation.getResponses().putIfAbsent(
                                "500",
                                new ApiResponse().description(
                                        "Unexpected internal server error"
                                )
                        );

                        operation.getResponses().forEach(
                                (code, response) -> {

                                    if (code.matches("[45][0-9]{2}")) {

                                        Schema<?> errorSchema =
                                                new Schema<>()
                                                        .$ref(
                                                                "#/components/schemas/ApiError"
                                                        );

                                        Content content = new Content()
                                                .addMediaType(
                                                        "application/json",
                                                        new MediaType()
                                                                .schema(errorSchema)
                                                );

                                        response.setContent(content);
                                    }
                                }
                        );
                    })
            );
        };
    }
}
