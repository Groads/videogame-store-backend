
package com.tecnm.merida.videogame_store_backend.persistence;

import com.tecnm.merida.videogame_store_backend.domain.User;
import com.tecnm.merida.videogame_store_backend.domain.repository.UserRepository;
import com.tecnm.merida.videogame_store_backend.persistence.crud.UsuarioCrudRepository;
import com.tecnm.merida.videogame_store_backend.persistence.entity.Usuario;
import com.tecnm.merida.videogame_store_backend.persistence.mapper.UserMapper;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.stream.StreamSupport;

@Repository
public class UsuarioRepository implements UserRepository {

    @Autowired
    private UsuarioCrudRepository usuarioCrudRepository;

    @Autowired
    private UserMapper mapper;

    @Override
    public List<User> getAll() {

        List<Usuario> usuarios = StreamSupport.stream(
                usuarioCrudRepository.findAll().spliterator(),
                false
        ).toList();

        return mapper.toUsers(usuarios);
    }

    @Override
    public Optional<User> getUser(int userId) {

        return usuarioCrudRepository.findById(userId)
                .map(mapper::toUser);
    }

    @Override
    public Optional<User> getByUsername(String username) {

        return usuarioCrudRepository.findByUsername(username)
                .map(mapper::toUser);
    }

    @Override
    public boolean existsByUsername(String username) {

        return usuarioCrudRepository.existsByUsername(username);
    }
}
