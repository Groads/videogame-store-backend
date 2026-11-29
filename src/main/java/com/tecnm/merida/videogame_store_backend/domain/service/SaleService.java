
package com.tecnm.merida.videogame_store_backend.domain.service;

import com.tecnm.merida.videogame_store_backend.domain.Sale;
import com.tecnm.merida.videogame_store_backend.domain.SaleItem;
import com.tecnm.merida.videogame_store_backend.domain.repository.SaleRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.PessimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
public class SaleService {

    @Autowired
    private SaleRepository saleRepository;

    public List<Sale> getAll() {

        return saleRepository.getAll();
    }

    public Optional<Sale> getSale(int saleId) {

        return saleRepository.getSale(saleId);
    }

    public List<Sale> getByClient(int clientId) {

        return saleRepository.getByClient(clientId);
    }

    public List<Sale> getByUser(int userId) {

        return saleRepository.getByUser(userId);
    }

    public Sale save(Sale sale, String username) {

        if (username == null || username.isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authentication is required"
            );
        }

        if (sale == null
                || sale.getClientId() == null
                || sale.getClientId() <= 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid client ID"
            );
        }

        if (sale.getItems() == null
                || sale.getItems().isEmpty()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "A sale must contain at least one product"
            );
        }

        Set<Integer> productIds = new HashSet<>();

        for (SaleItem item : sale.getItems()) {

            if (item == null
                    || item.getProductId() == null
                    || item.getProductId() <= 0
                    || item.getQuantity() == null
                    || item.getQuantity() <= 0) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Invalid sale item"
                );
            }

            if (!productIds.add(item.getProductId())) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Duplicate product in sale: "
                                + item.getProductId()
                );
            }
        }

        try {

            return saleRepository.save(sale, username);

        } catch (DataIntegrityViolationException e) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Sale conflicts with database constraints"
            );

        } catch (PessimisticLockingFailureException e) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Inventory is being updated. Please retry."
            );
        }
    }
}
