
package com.tecnm.merida.videogame_store_backend.web.controller;

import com.tecnm.merida.videogame_store_backend.domain.Client;
import com.tecnm.merida.videogame_store_backend.domain.service.ClientService;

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
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/clients")
@Tag(
        name = "Clients",
        description = "Store customer management"
)
@SecurityRequirement(name = "bearerAuth")
@ApiResponse(responseCode = "401", description = "Authentication required")
@ApiResponse(responseCode = "403", description = "Insufficient permissions")
public class ClientController {

    @Autowired
    private ClientService clientService;

    @Operation(
            summary = "Get all clients",
            description = "Available to ADMIN and SELLER."
    )
    @ApiResponse(responseCode = "200", description = "Clients retrieved")
    @GetMapping
    public ResponseEntity<List<Client>> getAll() {

        return ResponseEntity.ok(clientService.getAll());
    }

    @Operation(summary = "Get client by ID")
    @ApiResponse(responseCode = "200", description = "Client found")
    @ApiResponse(responseCode = "404", description = "Client not found", content = @Content)
    @GetMapping("/{id}")
    public ResponseEntity<Client> getClient(
            @Parameter(description = "Client identifier", example = "1")
            @PathVariable("id") int clientId) {

        return ResponseEntity.ok(
                clientService.getClient(clientId)
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "Client not found"
                                )
                        )
        );
    }

    @Operation(summary = "Get client by email")
    @ApiResponse(responseCode = "200", description = "Client found")
    @ApiResponse(responseCode = "404", description = "Client not found", content = @Content)
    @GetMapping("/email")
    public ResponseEntity<Client> getByEmail(
            @Parameter(
                    description = "Registered client email address",
                    example = "alex@example.com"
            )
            @RequestParam("email") String email) {

        return ResponseEntity.ok(
                clientService.getByEmail(email)
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "Client not found"
                                )
                        )
        );
    }

    @Operation(
            summary = "Create client",
            description = "Registers a new client. ADMIN and SELLER.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = Client.class),
                            examples = @ExampleObject(
                                    name = "New client",
                                    value = """
                                            {
                                                "firstName": "Alex",
                                                "lastName": "Garcia",
                                                "email": "alex@example.com",
                                                "phone": "9990000000",
                                                "active": true
                                            }
                                            """
                            )
                    )
            )
    )
    @ApiResponse(responseCode = "201", description = "Client created")
    @ApiResponse(responseCode = "400", description = "Invalid client data")
    @ApiResponse(responseCode = "409", description = "Email already registered")
    @PostMapping
    public ResponseEntity<Client> save(
            @Valid @RequestBody Client client) {

        Client savedClient = clientService.save(client);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequestUri()
                .path("/{id}")
                .buildAndExpand(savedClient.getClientId())
                .toUri();

        return ResponseEntity.created(location)
                .body(savedClient);
    }

    @Operation(
            summary = "Update client",
            description = "Updates client information. ADMIN and SELLER.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = Client.class),
                            examples = @ExampleObject(
                                    name = "Updated client",
                                    value = """
                                            {
                                                "firstName": "Alex",
                                                "lastName": "Garcia Lopez",
                                                "email": "alex@example.com",
                                                "phone": "9990000001",
                                                "active": true
                                            }
                                            """
                            )
                    )
            )
    )
    @ApiResponse(responseCode = "200", description = "Client updated")
    @ApiResponse(responseCode = "400", description = "Invalid client data")
    @ApiResponse(responseCode = "404", description = "Client not found")
    @ApiResponse(responseCode = "409", description = "Email already registered")
    @PutMapping("/{id}")
    public ResponseEntity<Client> update(
            @Parameter(description = "Client identifier to update", example = "1")
            @PathVariable("id") int clientId,
            @Valid @RequestBody Client client) {

        return ResponseEntity.ok(
                clientService.update(clientId, client)
        );
    }

    @Operation(
            summary = "Delete client",
            description = "Deletes a client without associated sales. ADMIN only."
    )
    @ApiResponse(responseCode = "204", description = "Client deleted", content = @Content)
    @ApiResponse(responseCode = "404", description = "Client not found", content = @Content)
    @ApiResponse(responseCode = "409", description = "Client has associated sales")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @Parameter(description = "Client identifier to delete", example = "1")
            @PathVariable("id") int clientId) {

        if (clientService.delete(clientId)) {
            return ResponseEntity.noContent().build();
        }

        throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Client not found"
        );
    }
}
