package com.tecnm.merida.videogame_store_backend.persistence.crud;

import com.tecnm.merida.videogame_store_backend.persistence.entity.Venta;
import org.springframework.data.repository.CrudRepository;

import java.util.List;

public interface VentaCrudRepository
        extends CrudRepository<Venta, Integer> {

    List<Venta> findByIdCliente(Integer idCliente);

    List<Venta> findByIdUsuario(Integer idUsuario);
}
