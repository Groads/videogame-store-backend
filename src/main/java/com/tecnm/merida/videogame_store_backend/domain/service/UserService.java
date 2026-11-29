
package com.tecnm.merida.videogame_store_backend.domain.service;

import com.tecnm.merida.videogame_store_backend.domain.User;
import com.tecnm.merida.videogame_store_backend.domain.repository.UserRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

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
}
