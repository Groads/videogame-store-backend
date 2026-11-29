
package com.tecnm.merida.videogame_store_backend.domain.service;

import com.tecnm.merida.videogame_store_backend.domain.Client;
import com.tecnm.merida.videogame_store_backend.domain.repository.ClientRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
public class ClientService {

    @Autowired
    private ClientRepository clientRepository;

    public List<Client> getAll() {

        return clientRepository.getAll();
    }

    public Optional<Client> getClient(int clientId) {

        return clientRepository.getClient(clientId);
    }

    public Optional<Client> getByEmail(String email) {

        return clientRepository.getByEmail(email);
    }

    public Client save(Client client) {

        if (clientRepository.existsByEmail(client.getEmail())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email already exists"
            );
        }

        client.setClientId(null);

        return saveClient(client);
    }

    public Client update(int clientId, Client client) {

        Client existingClient = getClient(clientId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Client not found"
                ));

        if (!Objects.equals(
                existingClient.getEmail(),
                client.getEmail()
        ) && clientRepository.existsByEmail(client.getEmail())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email already exists"
            );
        }

        client.setClientId(clientId);

        return saveClient(client);
    }

    private Client saveClient(Client client) {

        try {
            return clientRepository.save(client);

        } catch (DataIntegrityViolationException e) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Client conflicts with existing data"
            );
        }
    }

    public boolean delete(int clientId) {

        if (getClient(clientId).isEmpty()) {
            return false;
        }

        try {
            clientRepository.delete(clientId);
            return true;

        } catch (DataIntegrityViolationException e) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot delete a client associated with sales"
            );
        }
    }
}
