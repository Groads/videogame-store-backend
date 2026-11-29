
package com.tecnm.merida.videogame_store_backend.web.controller;

import com.tecnm.merida.videogame_store_backend.domain.Product;
import com.tecnm.merida.videogame_store_backend.domain.service.ProductService;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/products")
public class ProductController {

    @Autowired
    private ProductService productService;

    @GetMapping
    public ResponseEntity<List<Product>> getAll() {

        return ResponseEntity.ok(productService.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Product> getProduct(
            @PathVariable("id") int productId) {

        return ResponseEntity.of(
                productService.getProduct(productId)
        );
    }

    @GetMapping("/category/{id}")
    public ResponseEntity<List<Product>> getByCategory(
            @PathVariable("id") int categoryId) {

        return ResponseEntity.ok(
                productService.getByCategory(categoryId)
        );
    }

    @GetMapping("/scarce/{quantity}")
    public ResponseEntity<List<Product>> getScarceProducts(
            @PathVariable("quantity") int quantity) {

        return ResponseEntity.ok(
                productService.getScarceProducts(quantity)
        );
    }

    @GetMapping("/type/{type}")
    public ResponseEntity<List<Product>> getByType(
            @PathVariable("type") String type) {

        return ResponseEntity.ok(
                productService.getByType(type)
        );
    }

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

    @PutMapping("/{id}")
    public ResponseEntity<Product> update(
            @PathVariable("id") int productId,
            @Valid @RequestBody Product product) {

        return ResponseEntity.ok(
                productService.update(productId, product)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable("id") int productId) {

        if (productService.delete(productId)) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.notFound().build();
    }
}
