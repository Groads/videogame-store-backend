
package com.tecnm.merida.videogame_store_backend.web.controller;

import com.tecnm.merida.videogame_store_backend.domain.Sale;
import com.tecnm.merida.videogame_store_backend.domain.service.SaleService;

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
@RequestMapping("/sales")
@Tag(
        name = "Sales",
        description = "Transactional master-detail sales and inventory management"
)
@SecurityRequirement(name = "bearerAuth")
@ApiResponse(responseCode = "401", description = "Authentication required")
@ApiResponse(responseCode = "403", description = "Insufficient permissions")
public class SaleController {

    @Autowired
    private SaleService saleService;

    @Operation(
            summary = "Get all sales",
            description = "Returns sales with their associated product details."
    )
    @ApiResponse(responseCode = "200", description = "Sales retrieved")
    @GetMapping
    public ResponseEntity<List<Sale>> getAll() {

        return ResponseEntity.ok(saleService.getAll());
    }

    @Operation(
            summary = "Get sale by ID",
            description = "Returns a master sale record and all its details."
    )
    @ApiResponse(responseCode = "200", description = "Sale found")
    @ApiResponse(responseCode = "404", description = "Sale not found", content = @Content)
    @GetMapping("/{id}")
    public ResponseEntity<Sale> getSale(
            @Parameter(description = "Sale identifier", example = "1")
            @PathVariable("id") int saleId) {

        return ResponseEntity.ok(
                saleService.getSale(saleId)
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "Sale not found"
                                )
                        )
        );
    }

    @Operation(summary = "Get sales by client")
    @ApiResponse(responseCode = "200", description = "Client sales history retrieved")
    @GetMapping("/client/{id}")
    public ResponseEntity<List<Sale>> getByClient(
            @Parameter(description = "Client identifier", example = "1")
            @PathVariable("id") int clientId) {

        return ResponseEntity.ok(
                saleService.getByClient(clientId)
        );
    }

    @Operation(summary = "Get sales by user")
    @ApiResponse(responseCode = "200", description = "User sales history retrieved")
    @GetMapping("/user/{id}")
    public ResponseEntity<List<Sale>> getByUser(
            @Parameter(description = "User identifier", example = "1")
            @PathVariable("id") int userId) {

        return ResponseEntity.ok(
                saleService.getByUser(userId)
        );
    }

    @Operation(
            summary = "Create master-detail sale",
            description = """
                    Registers a complete sale with multiple products.

                    The authenticated user is assigned automatically.
                    Product prices are retrieved from the database.
                    Subtotals and total are calculated by the backend.
                    Product stock is updated within the transaction.

                    The master sale and its details are persisted
                    using JPA Cascade.

                    If any validation fails, the complete
                    transaction is rolled back.

                    Available to ADMIN and SELLER.
                    """,
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = Sale.class),
                            examples = {
                                    @ExampleObject(
                                            name = "Master-detail sale",
                                            summary = "Sale containing two different products",
                                            value = """
                                                    {
                                                        "clientId": 1,
                                                        "items": [
                                                            {
                                                                "productId": 1,
                                                                "quantity": 1
                                                            },
                                                            {
                                                                "productId": 2,
                                                                "quantity": 1
                                                            }
                                                        ]
                                                    }
                                                    """
                                    ),
                                    @ExampleObject(
                                            name = "Single product sale",
                                            value = """
                                                    {
                                                        "clientId": 1,
                                                        "items": [
                                                            {
                                                                "productId": 4,
                                                                "quantity": 2
                                                            }
                                                        ]
                                                    }
                                                    """
                                    )
                            }
                    )
            )
    )
    @ApiResponse(
            responseCode = "201",
            description = "Master-detail sale created successfully",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = Sale.class),
                    examples = @ExampleObject(
                            name = "Completed sale",
                            value = """
                                    {
                                        "saleId": 1,
                                        "clientId": 1,
                                        "userId": 1,
                                        "date": "2026-11-28T22:45:00",
                                        "total": 22998.00,
                                        "active": true,
                                        "items": [
                                            {
                                                "productId": 1,
                                                "quantity": 1,
                                                "unitPrice": 10999.00,
                                                "subtotal": 10999.00
                                            },
                                            {
                                                "productId": 2,
                                                "quantity": 1,
                                                "unitPrice": 11999.00,
                                                "subtotal": 11999.00
                                            }
                                        ]
                                    }
                                    """
                    )
            )
    )
    @ApiResponse(
            responseCode = "400",
            description = "Invalid sale, empty items, duplicate products or invalid quantity"
    )
    @ApiResponse(
            responseCode = "404",
            description = "Client or product not found"
    )
    @ApiResponse(
            responseCode = "409",
            description = "Insufficient stock, inactive record or transaction conflict"
    )
    @PostMapping
    public ResponseEntity<Sale> save(
            @Valid @RequestBody Sale sale,
            @Parameter(hidden = true)
            Principal principal) {

        String username = principal == null
                ? null
                : principal.getName();

        Sale savedSale = saleService.save(
                sale,
                username
        );

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequestUri()
                .path("/{id}")
                .buildAndExpand(savedSale.getSaleId())
                .toUri();

        return ResponseEntity.created(location)
                .body(savedSale);
    }
}
