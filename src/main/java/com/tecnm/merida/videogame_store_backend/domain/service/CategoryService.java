
package com.tecnm.merida.videogame_store_backend.domain.service;

import com.tecnm.merida.videogame_store_backend.domain.Category;
import com.tecnm.merida.videogame_store_backend.domain.repository.CategoryRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
public class CategoryService {

    @Autowired
    private CategoryRepository categoryRepository;

    public List<Category> getAll() {

        return categoryRepository.getAll();
    }

    public Optional<Category> getCategory(int categoryId) {

        return categoryRepository.getCategory(categoryId);
    }

    public Category save(Category category) {

        if (categoryRepository.existsByName(category.getName())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Category name already exists"
            );
        }

        category.setCategoryId(null);

        return saveCategory(category);
    }

    public Category update(int categoryId, Category category) {

        Category existingCategory = getCategory(categoryId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Category not found"
                ));

        if (!Objects.equals(
                existingCategory.getName(),
                category.getName()
        ) && categoryRepository.existsByName(category.getName())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Category name already exists"
            );
        }

        category.setCategoryId(categoryId);

        return saveCategory(category);
    }

    private Category saveCategory(Category category) {

        try {
            return categoryRepository.save(category);

        } catch (DataIntegrityViolationException e) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Category conflicts with existing data"
            );
        }
    }

    public boolean delete(int categoryId) {

        if (getCategory(categoryId).isEmpty()) {
            return false;
        }

        try {
            categoryRepository.delete(categoryId);
            return true;

        } catch (DataIntegrityViolationException e) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot delete a category associated with products"
            );
        }
    }
}
