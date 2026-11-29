
package com.tecnm.merida.videogame_store_backend.web.controller;

import com.tecnm.merida.videogame_store_backend.domain.Product;
import com.tecnm.merida.videogame_store_backend.domain.service.ProductService;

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
@RequestMapping("/products")
@Tag(
        name = "Products",
        description = "Video games, consoles and inventory management"
)
@SecurityRequirement(name = "bearerAuth")
@ApiResponse(responseCode = "401", description = "Authentication required")
@ApiResponse(responseCode = "403", description = "Insufficient permissions")
public class ProductController {

    @Autowired
    private ProductService productService;

    @Operation(
            summary = "Get all products",
            description = "Returns the product catalog. ADMIN and SELLER."
    )
    @ApiResponse(responseCode = "200", description = "Products retrieved")
    @GetMapping
    public ResponseEntity<List<Product>> getAll() {

        return ResponseEntity.ok(productService.getAll());
    }

    @Operation(summary = "Get product by ID")
    @ApiResponse(responseCode = "200", description = "Product found")
    @ApiResponse(responseCode = "404", description = "Product not found", content = @Content)
    @GetMapping("/{id}")
    public ResponseEntity<Product> getProduct(
            @Parameter(description = "Product identifier", example = "1")
            @PathVariable("id") int productId) {

        return ResponseEntity.ok(
                productService.getProduct(productId)
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "Product not found"
                                )
                        )
        );
    }

    @Operation(summary = "Get products by category")
    @ApiResponse(responseCode = "200", description = "Products retrieved")
    @ApiResponse(responseCode = "400", description = "Invalid category identifier")
    @ApiResponse(responseCode = "404", description = "Category not found")
    @GetMapping("/category/{id}")
    public ResponseEntity<List<Product>> getByCategory(
            @Parameter(description = "Category identifier", example = "1")
            @PathVariable("id") int categoryId) {

        return ResponseEntity.ok(
                productService.getByCategory(categoryId)
        );
    }

    @Operation(
            summary = "Get scarce products",
            description = "Returns active products with stock below the specified quantity."
    )
    @ApiResponse(responseCode = "200", description = "Scarce products retrieved")
    @ApiResponse(responseCode = "400", description = "Invalid quantity")
    @GetMapping("/scarce/{quantity}")
    public ResponseEntity<List<Product>> getScarceProducts(
            @Parameter(description = "Stock threshold", example = "5")
            @PathVariable("quantity") int quantity) {

        return ResponseEntity.ok(
                productService.getScarceProducts(quantity)
        );
    }

    @Operation(summary = "Get products by type")
    @ApiResponse(responseCode = "200", description = "Products retrieved")
    @ApiResponse(responseCode = "400", description = "Invalid product type")
    @GetMapping("/type/{type}")
    public ResponseEntity<List<Product>> getByType(
            @Parameter(
                    description = "Product type",
                    example = "GAME",
                    schema = @Schema(
                            allowableValues = {"GAME", "CONSOLE"}
                    )
            )
            @PathVariable("type") String type) {

        return ResponseEntity.ok(
                productService.getByType(type)
        );
    }

    @Operation(
            summary = "Create product",
            description = "Registers a video game or console. ADMIN only.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = Product.class),
                            examples = {
                                    @ExampleObject(
                                            name = "Video game",
                                            value = """
                                                    {
                                                        "categoryId": 1,
                                                        "name": "Example Video Game",
                                                        "description": "Adventure video game",
                                                        "type": "GAME",
                                                        "platform": "PlayStation 5",
                                                        "price": 999.00,
                                                        "stock": 15,
                                                        "active": true
                                                    }
                                                    """
                                    ),
                                    @ExampleObject(
                                            name = "Console",
                                            value = """
                                                    {
                                                        "categoryId": 1,
                                                        "name": "Example Console",
                                                        "description": "Home gaming console",
                                                        "type": "CONSOLE",
                                                        "platform": "PlayStation",
                                                        "price": 10999.00,
                                                        "stock": 10,
                                                        "active": true
                                                    }
                                                    """
                                    )
                            }
                    )
            )
    )
    @ApiResponse(responseCode = "201", description = "Product created")
    @ApiResponse(responseCode = "400", description = "Invalid product data")
    @ApiResponse(responseCode = "404", description = "Category not found")
    @ApiResponse(responseCode = "409", description = "Database constraint conflict")
    @PostMapping
    public ResponseEntity<Product> save(
            @Valid @RequestBody Product product) {

        Product savedProduct = productService.save(product);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequestUri()
                .path("/{id}")
                .buildAndExpand(savedProduct.getProductId())
                .toUri();

        return ResponseEntity.created(location)
                .body(savedProduct);
    }

    @Operation(
            summary = "Update product",
            description = "Updates product information and stock. ADMIN only.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = Product.class),
                            examples = @ExampleObject(
                                    name = "Updated product",
                                    value = """
                                            {
                                                "categoryId": 1,
                                                "name": "Example Video Game",
                                                "description": "Updated game description",
                                                "type": "GAME",
                                                "platform": "PlayStation 5",
                                                "price": 899.00,
                                                "stock": 20,
                                                "active": true
                                            }
                                            """
                            )
                    )
            )
    )
    @ApiResponse(responseCode = "200", description = "Product updated")
    @ApiResponse(responseCode = "400", description = "Invalid product data")
    @ApiResponse(responseCode = "404", description = "Product or category not found")
    @ApiResponse(responseCode = "409", description = "Database constraint conflict")
    @PutMapping("/{id}")
    public ResponseEntity<Product> update(
            @Parameter(description = "Product identifier to update", example = "1")
            @PathVariable("id") int productId,
            @Valid @RequestBody Product product) {

        return ResponseEntity.ok(
                productService.update(productId, product)
        );
    }

    @Operation(
            summary = "Delete product",
            description = "Deletes a product without associated sales. ADMIN only."
    )
    @ApiResponse(responseCode = "204", description = "Product deleted", content = @Content)
    @ApiResponse(responseCode = "404", description = "Product not found", content = @Content)
    @ApiResponse(responseCode = "409", description = "Product has associated sales")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @Parameter(description = "Product identifier to delete", example = "1")
            @PathVariable("id") int productId) {

        if (productService.delete(productId)) {
            return ResponseEntity.noContent().build();
        }

        throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Product not found"
        );
    }
}
