package com.tecnm.merida.videogame_store_backend.domain.repository;

import com.tecnm.merida.videogame_store_backend.domain.Product;

import java.util.List;
import java.util.Optional;

public interface ProductRepository {

    List<Product> getAll();

    Optional<Product> getProduct(int productId);

    List<Product> getByCategory(int categoryId);

    List<Product> getScarceProducts(int quantity);

    List<Product> getByType(String type);

    Product save(Product product);

    void delete(int productId);
}
