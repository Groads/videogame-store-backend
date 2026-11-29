
package com.tecnm.merida.videogame_store_backend.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import org.springframework.http.HttpStatus;

import java.time.Instant;
import java.util.Map;

@Schema(
        name = "ApiError",
        description = "Standard API error response"
)
public record ApiError(

        @Schema(example = "2026-11-29T18:00:00Z")
        String timestamp,

        @Schema(example = "400")
        int status,

        @Schema(example = "Bad Request")
        String error,

        @Schema(example = "Request validation failed")
        String message,

        @Schema(example = "/videogame/api/products")
        String path,

        Map<String, String> fieldErrors

) {

    public static ApiError of(
            int status,
            String message,
            String path,
            Map<String, String> fieldErrors) {

        HttpStatus httpStatus = HttpStatus.resolve(status);

        String error = httpStatus != null
                ? httpStatus.getReasonPhrase()
                : "HTTP Error";

        return new ApiError(
                Instant.now().toString(),
                status,
                error,
                message,
                path,
                fieldErrors
        );
    }
}
