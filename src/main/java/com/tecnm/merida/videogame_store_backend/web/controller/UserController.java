
package com.tecnm.merida.videogame_store_backend.web.controller;

import com.tecnm.merida.videogame_store_backend.domain.User;
import com.tecnm.merida.videogame_store_backend.domain.service.UserService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping
    public ResponseEntity<List<User>> getAll() {

        return ResponseEntity.ok(userService.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<User> getUser(
            @PathVariable("id") int userId) {

        return ResponseEntity.of(
                userService.getUser(userId)
        );
    }

    @GetMapping("/username/{username}")
    public ResponseEntity<User> getByUsername(
            @PathVariable("username") String username) {

        return ResponseEntity.of(
                userService.getByUsername(username)
        );
    }
}
