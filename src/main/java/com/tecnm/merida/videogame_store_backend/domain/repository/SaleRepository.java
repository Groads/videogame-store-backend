

package com.tecnm.merida.videogame_store_backend.domain.repository;

import com.tecnm.merida.videogame_store_backend.domain.Sale;

import java.util.List;
import java.util.Optional;

public interface SaleRepository {

    List<Sale> getAll();

    Optional<Sale> getSale(int saleId);

    List<Sale> getByClient(int clientId);

    List<Sale> getByUser(int userId);

    Sale save(Sale sale, String username);
}
