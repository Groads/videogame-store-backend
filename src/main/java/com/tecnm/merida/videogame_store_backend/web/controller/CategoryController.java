
package com.tecnm.merida.videogame_store_backend.web.controller;

import com.tecnm.merida.videogame_store_backend.domain.Category;
import com.tecnm.merida.videogame_store_backend.domain.service.CategoryService;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/categories")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    @GetMapping
    public ResponseEntity<List<Category>> getAll() {

        return ResponseEntity.ok(categoryService.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Category> getCategory(
            @PathVariable("id") int categoryId) {

        return ResponseEntity.of(
                categoryService.getCategory(categoryId)
        );
    }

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

    @PutMapping("/{id}")
    public ResponseEntity<Category> update(
            @PathVariable("id") int categoryId,
            @Valid @RequestBody Category category) {

        return ResponseEntity.ok(
                categoryService.update(categoryId, category)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable("id") int categoryId) {

        if (categoryService.delete(categoryId)) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.notFound().build();
    }
}
