package com.tecnm.merida.videogame_store_backend.persistence.crud;

import com.tecnm.merida.videogame_store_backend.persistence.entity.Cliente;
import org.springframework.data.repository.CrudRepository;

import java.util.Optional;

public interface ClienteCrudRepository
        extends CrudRepository<Cliente, Integer> {

    Optional<Cliente> findByCorreo(String correo);

    boolean existsByCorreo(String correo);
}
