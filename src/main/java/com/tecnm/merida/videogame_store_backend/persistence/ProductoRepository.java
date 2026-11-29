package com.tecnm.merida.videogame_store_backend.persistence;

import com.tecnm.merida.videogame_store_backend.domain.Product;
import com.tecnm.merida.videogame_store_backend.domain.repository.ProductRepository;
import com.tecnm.merida.videogame_store_backend.persistence.crud.ProductoCrudRepository;
import com.tecnm.merida.videogame_store_backend.persistence.entity.Producto;
import com.tecnm.merida.videogame_store_backend.persistence.mapper.ProductMapper;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.stream.StreamSupport;

@Repository
public class ProductoRepository implements ProductRepository {

    @Autowired
    private ProductoCrudRepository productoCrudRepository;

    @Autowired
    private ProductMapper mapper;

    @Override
    public List<Product> getAll() {

        List<Producto> productos = StreamSupport.stream(
                productoCrudRepository.findAll().spliterator(),
                false
        ).toList();

        return mapper.toProducts(productos);
    }

    @Override
    public Optional<Product> getProduct(int productId) {

        return productoCrudRepository.findById(productId)
                .map(mapper::toProduct);
    }

    @Override
    public List<Product> getByCategory(int categoryId) {

        List<Producto> productos =
                productoCrudRepository
                        .findByIdCategoriaOrderByNombreAsc(categoryId);

        return mapper.toProducts(productos);
    }

    @Override
    public List<Product> getScarceProducts(int quantity) {

        List<Producto> productos =
                productoCrudRepository
                        .findByStockLessThanAndEstado(quantity, true);

        return mapper.toProducts(productos);
    }

    @Override
    public List<Product> getByType(String type) {

        List<Producto> productos =
                productoCrudRepository
                        .findByTipoOrderByNombreAsc(type);

        return mapper.toProducts(productos);
    }

    @Override
    public Product save(Product product) {

        Producto producto = mapper.toProducto(product);

        return mapper.toProduct(
                productoCrudRepository.save(producto)
        );
    }

    @Override
    public void delete(int productId) {

        productoCrudRepository.deleteById(productId);
    }
}
