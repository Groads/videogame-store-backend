package com.tecnm.merida.videogame_store_backend.persistence.mapper;

import com.tecnm.merida.videogame_store_backend.domain.Sale;
import com.tecnm.merida.videogame_store_backend.persistence.entity.Venta;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;

import java.util.List;

@Mapper(componentModel = "spring", uses = {SaleItemMapper.class})
public interface SaleMapper {

    @Mappings({
            @Mapping(source = "idVenta", target = "saleId"),
            @Mapping(source = "idCliente", target = "clientId"),
            @Mapping(source = "idUsuario", target = "userId"),
            @Mapping(source = "fecha", target = "date"),
            @Mapping(source = "total", target = "total"),
            @Mapping(source = "estado", target = "active"),
            @Mapping(source = "productos", target = "items")
    })
    Sale toSale(Venta venta);

    List<Sale> toSales(List<Venta> ventas);

    @Mappings({
            @Mapping(source = "clientId", target = "idCliente"),
            @Mapping(source = "items", target = "productos"),
            @Mapping(target = "idVenta", ignore = true),
            @Mapping(target = "idUsuario", ignore = true),
            @Mapping(target = "fecha", ignore = true),
            @Mapping(target = "total", ignore = true),
            @Mapping(target = "estado", ignore = true),
            @Mapping(target = "cliente", ignore = true),
            @Mapping(target = "usuario", ignore = true)
    })
    Venta toVenta(Sale sale);
}
