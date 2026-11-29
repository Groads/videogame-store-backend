
package com.tecnm.merida.videogame_store_backend.web.controller;

import com.tecnm.merida.videogame_store_backend.domain.Sale;
import com.tecnm.merida.videogame_store_backend.domain.service.SaleService;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/sales")
public class SaleController {

    @Autowired
    private SaleService saleService;

    @GetMapping
    public ResponseEntity<List<Sale>> getAll() {

        return ResponseEntity.ok(saleService.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Sale> getSale(
            @PathVariable("id") int saleId) {

        return ResponseEntity.of(
                saleService.getSale(saleId)
        );
    }

    @GetMapping("/client/{id}")
    public ResponseEntity<List<Sale>> getByClient(
            @PathVariable("id") int clientId) {

        return ResponseEntity.ok(
                saleService.getByClient(clientId)
        );
    }

    @GetMapping("/user/{id}")
    public ResponseEntity<List<Sale>> getByUser(
            @PathVariable("id") int userId) {

        return ResponseEntity.ok(
                saleService.getByUser(userId)
        );
    }

    @PostMapping
    public ResponseEntity<Sale> save(
            @Valid @RequestBody Sale sale,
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
