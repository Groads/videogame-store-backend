
package com.tecnm.merida.videogame_store_backend.web.controller;

import com.tecnm.merida.videogame_store_backend.domain.User;
import com.tecnm.merida.videogame_store_backend.domain.dto.UserRequest;
import com.tecnm.merida.videogame_store_backend.domain.service.UserService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.security.Principal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/users")
@Tag(
        name = "Users",
        description = "User administration. Restricted to ADMIN."
)
@SecurityRequirement(name = "bearerAuth")
@ApiResponse(responseCode = "401", description = "Authentication required")
@ApiResponse(responseCode = "403", description = "Administrator role required")
public class UserController {

    @Autowired
    private UserService userService;

    @Operation(
            summary = "Get all users",
            description = "Returns registered users without exposing passwords."
    )
    @ApiResponse(responseCode = "200", description = "Users retrieved")
    @GetMapping
    public ResponseEntity<List<User>> getAll() {

        return ResponseEntity.ok(
                userService.getAll()
        );
    }

    @Operation(summary = "Get user by ID")
    @ApiResponse(responseCode = "200", description = "User found")
    @ApiResponse(responseCode = "404", description = "User not found", content = @Content)
    @GetMapping("/{id}")
    public ResponseEntity<User> getUser(
            @Parameter(description = "User identifier", example = "1")
            @PathVariable("id") int userId) {

        return ResponseEntity.ok(
                userService.getUser(userId)
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "User not found"
                                )
                        )
        );
    }

    @Operation(summary = "Get user by username")
    @ApiResponse(responseCode = "200", description = "User found")
    @ApiResponse(responseCode = "404", description = "User not found", content = @Content)
    @GetMapping("/username/{username}")
    public ResponseEntity<User> getByUsername(
            @Parameter(description = "Registered username", example = "admin")
            @PathVariable("username") String username) {

        return ResponseEntity.ok(
                userService.getByUsername(username)
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "User not found"
                                )
                        )
        );
    }

    @Operation(
            summary = "Create user",
            description = """
                    Registers an ADMIN or SELLER.
                    Passwords must contain at least 12 characters
                    and no more than 72 UTF-8 bytes.
                    Passwords are hashed using BCrypt.
                    """,
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = UserRequest.class),
                            examples = @ExampleObject(
                                    name = "New seller",
                                    value = """
                                            {
                                                "username": "seller_demo",
                                                "name": "Store Seller",
                                                "role": "SELLER",
                                                "active": true,
                                                "password": "REPLACE_WITH_A_NEW_PASSWORD"
                                            }
                                            """
                            )
                    )
            )
    )
    @ApiResponse(responseCode = "201", description = "User created")
    @ApiResponse(responseCode = "400", description = "Invalid user data")
    @ApiResponse(responseCode = "409", description = "Username already registered")
    @PostMapping
    public ResponseEntity<User> save(
            @Valid @RequestBody UserRequest request) {

        User savedUser = userService.save(request);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequestUri()
                .path("/{id}")
                .buildAndExpand(savedUser.getUserId())
                .toUri();

        return ResponseEntity.created(location)
                .body(savedUser);
    }

    @Operation(
            summary = "Update user",
            description = """
                    Updates a registered user.
                    Username cannot be changed.
                    Omitting password preserves the current password.
                    Administrators cannot remove their own administrative access.
                    """,
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = UserRequest.class),
                            examples = {
                                    @ExampleObject(
                                            name = "Preserve password",
                                            value = """
                                                    {
                                                        "username": "seller_demo",
                                                        "name": "Updated Store Seller",
                                                        "role": "SELLER",
                                                        "active": true
                                                    }
                                                    """
                                    ),
                                    @ExampleObject(
                                            name = "Change password",
                                            value = """
                                                    {
                                                        "username": "seller_demo",
                                                        "name": "Store Seller",
                                                        "role": "SELLER",
                                                        "active": true,
                                                        "password": "REPLACE_WITH_A_NEW_PASSWORD"
                                                    }
                                                    """
                                    )
                            }
                    )
            )
    )
    @ApiResponse(responseCode = "200", description = "User updated")
    @ApiResponse(responseCode = "400", description = "Invalid data or username modification")
    @ApiResponse(responseCode = "404", description = "User not found")
    @ApiResponse(responseCode = "409", description = "Administrator account protection")
    @PutMapping("/{id}")
    public ResponseEntity<User> update(
            @Parameter(description = "User identifier to update", example = "2")
            @PathVariable("id") int userId,
            @Valid @RequestBody UserRequest request,
            @Parameter(hidden = true)
            Principal principal) {

        return ResponseEntity.ok(
                userService.update(
                        userId,
                        request,
                        principal.getName()
                )
        );
    }

    @Operation(
            summary = "Deactivate user",
            description = """
                    Performs a logical deletion.
                    The user remains stored for sales history.
                    Inactive users cannot authenticate or use their JWT.
                    """
    )
    @ApiResponse(responseCode = "204", description = "User deactivated", content = @Content)
    @ApiResponse(responseCode = "404", description = "User not found", content = @Content)
    @ApiResponse(responseCode = "409", description = "Cannot deactivate own account")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @Parameter(description = "User identifier to deactivate", example = "2")
            @PathVariable("id") int userId,
            @Parameter(hidden = true)
            Principal principal) {

        if (userService.delete(
                userId,
                principal.getName())) {

            return ResponseEntity.noContent().build();
        }

        throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "User not found"
        );
    }
}
