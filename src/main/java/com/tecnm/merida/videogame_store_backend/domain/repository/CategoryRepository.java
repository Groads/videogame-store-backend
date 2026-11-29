package com.tecnm.merida.videogame_store_backend.domain.repository;

import com.tecnm.merida.videogame_store_backend.domain.Category;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository {

    List<Category> getAll();

    Optional<Category> getCategory(int categoryId);

    boolean existsByName(String name);

    Category save(Category category);

    void delete(int categoryId);
}
