
package com.tecnm.merida.videogame_store_backend.domain.repository;

import com.tecnm.merida.videogame_store_backend.domain.Client;

import java.util.List;
import java.util.Optional;

public interface ClientRepository {

    List<Client> getAll();

    Optional<Client> getClient(int clientId);

    Optional<Client> getByEmail(String email);

    boolean existsByEmail(String email);

    Client save(Client client);

    void delete(int clientId);
}
