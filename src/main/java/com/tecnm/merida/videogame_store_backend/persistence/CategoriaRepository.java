package com.tecnm.merida.videogame_store_backend.persistence;

import com.tecnm.merida.videogame_store_backend.domain.Category;
import com.tecnm.merida.videogame_store_backend.domain.repository.CategoryRepository;
import com.tecnm.merida.videogame_store_backend.persistence.crud.CategoriaCrudRepository;
import com.tecnm.merida.videogame_store_backend.persistence.entity.Categoria;
import com.tecnm.merida.videogame_store_backend.persistence.mapper.CategoryMapper;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.stream.StreamSupport;

@Repository
public class CategoriaRepository implements CategoryRepository {

    @Autowired
    private CategoriaCrudRepository categoriaCrudRepository;

    @Autowired
    private CategoryMapper mapper;

    @Override
    public List<Category> getAll() {

        List<Categoria> categorias = StreamSupport.stream(
                categoriaCrudRepository.findAll().spliterator(),
                false
        ).toList();

        return mapper.toCategories(categorias);
    }

    @Override
    public Optional<Category> getCategory(int categoryId) {

        return categoriaCrudRepository.findById(categoryId)
                .map(mapper::toCategory);
    }

    @Override
    public boolean existsByName(String name) {

        return categoriaCrudRepository.existsByNombre(name);
    }

    @Override
    public Category save(Category category) {

        Categoria categoria = mapper.toCategoria(category);

        return mapper.toCategory(
                categoriaCrudRepository.save(categoria)
        );
    }

    @Override
    public void delete(int categoryId) {

        categoriaCrudRepository.deleteById(categoryId);
    }
}
