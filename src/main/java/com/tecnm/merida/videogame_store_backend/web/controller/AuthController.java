
package com.tecnm.merida.videogame_store_backend.web.controller;

import com.tecnm.merida.videogame_store_backend.domain.dto.AuthenticationRequest;
import com.tecnm.merida.videogame_store_backend.domain.dto.AuthenticationResponse;
import com.tecnm.merida.videogame_store_backend.web.security.JwtUtil;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AccountStatusException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;

import org.springframework.web.server.ResponseStatusException;
@RestController
@RequestMapping("/auth")
@Tag(
        name = "Authentication",
        description = "User authentication and JWT generation"
)
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtil jwtUtil;

    @Operation(
            summary = "Authenticate user",
            description = "Authenticates an active user and returns a signed JWT.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(
                                    implementation = AuthenticationRequest.class
                            ),
                            examples = @ExampleObject(
                                    name = "Administrator login",
                                    value = """
                                            {
                                                "username": "admin",
                                                "password": "YOUR_PASSWORD"
                                            }
                                            """
                            )
                    )
            )
    )
    @ApiResponse(
            responseCode = "200",
            description = "Authentication successful",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(
                            implementation = AuthenticationResponse.class
                    )
            )
    )
    @ApiResponse(
            responseCode = "400",
            description = "Invalid request"
    )
    @ApiResponse(
            responseCode = "401",
            description = "Invalid credentials or inactive account",
            content = @Content
    )
    @PostMapping("/login")
    public ResponseEntity<AuthenticationResponse> login(
            @Valid @RequestBody AuthenticationRequest request) {

        if (request.getPassword()
                .getBytes(StandardCharsets.UTF_8).length > 72) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid credentials"
            );
        }

        try {

            Authentication authentication =
                    authenticationManager.authenticate(
                            new UsernamePasswordAuthenticationToken(
                                    request.getUsername(),
                                    request.getPassword()
                            )
                    );

            String jwt = jwtUtil.generateToken(
                    authentication.getName()
            );

            return ResponseEntity.ok(
                    new AuthenticationResponse(jwt)
            );

        } catch (BadCredentialsException
                 | AccountStatusException e) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid credentials"
            );
        }
    }
}
