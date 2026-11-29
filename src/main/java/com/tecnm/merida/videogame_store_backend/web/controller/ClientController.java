
package com.tecnm.merida.videogame_store_backend.web.controller;

import com.tecnm.merida.videogame_store_backend.domain.Client;
import com.tecnm.merida.videogame_store_backend.domain.service.ClientService;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/clients")
public class ClientController {

    @Autowired
    private ClientService clientService;

    @GetMapping
    public ResponseEntity<List<Client>> getAll() {

        return ResponseEntity.ok(clientService.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Client> getClient(
            @PathVariable("id") int clientId) {

        return ResponseEntity.of(
                clientService.getClient(clientId)
        );
    }

    @GetMapping("/email")
    public ResponseEntity<Client> getByEmail(
            @RequestParam("email") String email) {

        return ResponseEntity.of(
                clientService.getByEmail(email)
        );
    }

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

    @PutMapping("/{id}")
    public ResponseEntity<Client> update(
            @PathVariable("id") int clientId,
            @Valid @RequestBody Client client) {

        return ResponseEntity.ok(
                clientService.update(clientId, client)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable("id") int clientId) {

        if (clientService.delete(clientId)) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.notFound().build();
    }
}
