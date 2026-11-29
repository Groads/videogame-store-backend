
package com.tecnm.merida.videogame_store_backend.domain.service;

import com.tecnm.merida.videogame_store_backend.domain.Product;
import com.tecnm.merida.videogame_store_backend.domain.repository.ProductRepository;
import com.tecnm.merida.videogame_store_backend.domain.repository.CategoryRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    public List<Product> getAll() {

        return productRepository.getAll();
    }

    public Optional<Product> getProduct(int productId) {

        return productRepository.getProduct(productId);
    }

    public List<Product> getByCategory(int categoryId) {

        validateCategory(categoryId);

        return productRepository.getByCategory(categoryId);
    }

    public List<Product> getScarceProducts(int quantity) {

        if (quantity < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Quantity cannot be negative"
            );
        }

        return productRepository.getScarceProducts(quantity);
    }

    public List<Product> getByType(String type) {

        if (!"CONSOLE".equals(type) && !"GAME".equals(type)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Type must be CONSOLE or GAME"
            );
        }

        return productRepository.getByType(type);
    }

    public Product save(Product product) {

        validateCategory(product.getCategoryId());

        product.setProductId(null);

        return saveProduct(product);
    }

    public Product update(int productId, Product product) {

        if (getProduct(productId).isEmpty()) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Product not found"
            );
        }

        validateCategory(product.getCategoryId());

        product.setProductId(productId);

        return saveProduct(product);
    }

    private Product saveProduct(Product product) {

        try {
            return productRepository.save(product);

        } catch (DataIntegrityViolationException e) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Product conflicts with database constraints"
            );
        }
    }

    public boolean delete(int productId) {

        if (getProduct(productId).isEmpty()) {
            return false;
        }

        try {
            productRepository.delete(productId);
            return true;

        } catch (DataIntegrityViolationException e) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot delete a product associated with sales"
            );
        }
    }

    private void validateCategory(Integer categoryId) {

        if (categoryId == null || categoryId <= 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid category ID"
            );
        }

        if (categoryRepository.getCategory(categoryId).isEmpty()) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Category not found"
            );
        }
    }
}
