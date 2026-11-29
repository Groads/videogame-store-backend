
package com.tecnm.merida.videogame_store_backend.persistence;

import com.tecnm.merida.videogame_store_backend.domain.Client;
import com.tecnm.merida.videogame_store_backend.domain.repository.ClientRepository;
import com.tecnm.merida.videogame_store_backend.persistence.crud.ClienteCrudRepository;
import com.tecnm.merida.videogame_store_backend.persistence.entity.Cliente;
import com.tecnm.merida.videogame_store_backend.persistence.mapper.ClientMapper;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.stream.StreamSupport;

@Repository
public class ClienteRepository implements ClientRepository {

    @Autowired
    private ClienteCrudRepository clienteCrudRepository;

    @Autowired
    private ClientMapper mapper;

    @Override
    public List<Client> getAll() {

        List<Cliente> clientes = StreamSupport.stream(
                clienteCrudRepository.findAll().spliterator(),
                false
        ).toList();

        return mapper.toClients(clientes);
    }

    @Override
    public Optional<Client> getClient(int clientId) {

        return clienteCrudRepository.findById(clientId)
                .map(mapper::toClient);
    }

    @Override
    public Optional<Client> getByEmail(String email) {

        return clienteCrudRepository.findByCorreo(email)
                .map(mapper::toClient);
    }

    @Override
    public boolean existsByEmail(String email) {

        return clienteCrudRepository.existsByCorreo(email);
    }

    @Override
    public Client save(Client client) {

        Cliente cliente = mapper.toCliente(client);

        return mapper.toClient(
                clienteCrudRepository.save(cliente)
        );
    }

    @Override
    public void delete(int clientId) {

        clienteCrudRepository.deleteById(clientId);
    }
}
