
package com.tecnm.merida.videogame_store_backend.web.controller;

import com.tecnm.merida.videogame_store_backend.domain.Category;
import com.tecnm.merida.videogame_store_backend.domain.service.CategoryService;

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
@RequestMapping("/categories")
@Tag(
        name = "Categories",
        description = "Video game and console category management"
)
@SecurityRequirement(name = "bearerAuth")
@ApiResponse(responseCode = "401", description = "Authentication required")
@ApiResponse(responseCode = "403", description = "Insufficient permissions")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    @Operation(
            summary = "Get all categories",
            description = "Available to ADMIN and SELLER."
    )
    @ApiResponse(responseCode = "200", description = "Categories retrieved")
    @GetMapping
    public ResponseEntity<List<Category>> getAll() {

        return ResponseEntity.ok(categoryService.getAll());
    }

    @Operation(summary = "Get category by ID")
    @ApiResponse(responseCode = "200", description = "Category found")
    @ApiResponse(responseCode = "404", description = "Category not found", content = @Content)
    @GetMapping("/{id}")
    public ResponseEntity<Category> getCategory(
            @Parameter(description = "Category identifier", example = "1")
            @PathVariable("id") int categoryId) {
        return ResponseEntity.ok(
                categoryService.getCategory(categoryId)
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "Category not found"
                                )
                        )
        );
    }

    @Operation(
            summary = "Create category",
            description = "Creates a new category. ADMIN only.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = Category.class),
                            examples = @ExampleObject(
                                    name = "New category",
                                    value = """
                                            {
                                                "name": "Retro Gaming",
                                                "description": "Classic consoles and video games",
                                                "active": true
                                            }
                                            """
                            )
                    )
            )
    )
    @ApiResponse(responseCode = "201", description = "Category created")
    @ApiResponse(responseCode = "400", description = "Invalid category data")
    @ApiResponse(responseCode = "409", description = "Category already exists")
    @PostMapping
    public ResponseEntity<Category> save(
            @Valid @RequestBody Category category) {

        Category savedCategory = categoryService.save(category);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequestUri()
                .path("/{id}")
                .buildAndExpand(savedCategory.getCategoryId())
                .toUri();

        return ResponseEntity.created(location)
                .body(savedCategory);
    }

    @Operation(
            summary = "Update category",
            description = "Updates an existing category. ADMIN only.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = Category.class),
                            examples = @ExampleObject(
                                    name = "Updated category",
                                    value = """
                                            {
                                                "name": "Retro Gaming",
                                                "description": "Updated classic gaming catalog",
                                                "active": true
                                            }
                                            """
                            )
                    )
            )
    )
    @ApiResponse(responseCode = "200", description = "Category updated")
    @ApiResponse(responseCode = "400", description = "Invalid category data")
    @ApiResponse(responseCode = "404", description = "Category not found")
    @ApiResponse(responseCode = "409", description = "Category name already exists")
    @PutMapping("/{id}")
    public ResponseEntity<Category> update(
            @Parameter(description = "Category identifier to update", example = "1")
            @PathVariable("id") int categoryId,
            @Valid @RequestBody Category category) {

        return ResponseEntity.ok(
                categoryService.update(categoryId, category)
        );
    }

    @Operation(
            summary = "Delete category",
            description = "Deletes a category without associated products. ADMIN only."
    )
    @ApiResponse(responseCode = "204", description = "Category deleted", content = @Content)
    @ApiResponse(responseCode = "404", description = "Category not found", content = @Content)
    @ApiResponse(responseCode = "409", description = "Category has associated products")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @Parameter(description = "Category identifier to delete", example = "1")
            @PathVariable("id") int categoryId) {

        if (categoryService.delete(categoryId)) {
            return ResponseEntity.noContent().build();
        }

        throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Category not found"
        );
    }
}
