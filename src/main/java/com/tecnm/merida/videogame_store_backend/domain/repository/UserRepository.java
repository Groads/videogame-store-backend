
package com.tecnm.merida.videogame_store_backend.domain.repository;

import com.tecnm.merida.videogame_store_backend.domain.User;

import java.util.List;
import java.util.Optional;

public interface UserRepository {

    List<User> getAll();

    Optional<User> getUser(int userId);

    Optional<User> getByUsername(String username);

    boolean existsByUsername(String username);

    User save(User user, String passwordHash);
}
