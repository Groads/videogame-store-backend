
package com.tecnm.merida.videogame_store_backend.domain.service;

import com.tecnm.merida.videogame_store_backend.domain.User;
import com.tecnm.merida.videogame_store_backend.domain.dto.UserRequest;
import com.tecnm.merida.videogame_store_backend.domain.repository.UserRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public List<User> getAll() {

        return userRepository.getAll();
    }

    public Optional<User> getUser(int userId) {

        return userRepository.getUser(userId);
    }

    public Optional<User> getByUsername(String username) {

        return userRepository.getByUsername(username);
    }

    public boolean existsByUsername(String username) {

        return userRepository.existsByUsername(username);
    }

    public User save(UserRequest request) {

        if (existsByUsername(request.getUsername())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Username already exists"
            );
        }

        String passwordHash = encodePassword(
                request.getPassword()
        );

        User user = new User();

        user.setUsername(request.getUsername());
        user.setName(request.getName());
        user.setRole(request.getRole());
        user.setActive(request.getActive());

        return saveUser(user, passwordHash);
    }

    public User update(
            int userId,
            UserRequest request,
            String authenticatedUsername) {

        User existingUser = getUser(userId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "User not found"
                        )
                );

        if (!Objects.equals(
                existingUser.getUsername(),
                request.getUsername())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Username cannot be changed"
            );
        }

        if (existingUser.getUsername()
                .equals(authenticatedUsername)
                && (!Boolean.TRUE.equals(request.getActive())
                || !"ADMIN".equals(request.getRole()))) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot remove your own administrator access"
            );
        }

        existingUser.setName(request.getName());
        existingUser.setRole(request.getRole());
        existingUser.setActive(request.getActive());

        String passwordHash = null;

        if (request.getPassword() != null) {

            passwordHash = encodePassword(
                    request.getPassword()
            );
        }

        return saveUser(existingUser, passwordHash);
    }

    public boolean delete(
            int userId,
            String authenticatedUsername) {

        Optional<User> result = getUser(userId);

        if (result.isEmpty()) {
            return false;
        }

        User user = result.get();

        if (user.getUsername()
                .equals(authenticatedUsername)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot deactivate your own account"
            );
        }

        user.setActive(false);

        saveUser(user, null);

        return true;
    }

    private String encodePassword(String password) {

        if (password == null
                || password.isBlank()
                || password.length() < 12
                || password.getBytes(
                StandardCharsets.UTF_8
        ).length > 72) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Password must contain at least 12 characters and at most 72 UTF-8 bytes"
            );
        }

        return passwordEncoder.encode(password);
    }

    private User saveUser(
            User user,
            String passwordHash) {

        try {

            return userRepository.save(
                    user,
                    passwordHash
            );

        } catch (DataIntegrityViolationException e) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "User conflicts with existing data"
            );
        }
    }
}
