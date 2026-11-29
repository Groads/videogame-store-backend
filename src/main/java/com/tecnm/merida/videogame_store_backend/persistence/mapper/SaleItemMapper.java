package com.tecnm.merida.videogame_store_backend.persistence.mapper;

import com.tecnm.merida.videogame_store_backend.domain.SaleItem;
import com.tecnm.merida.videogame_store_backend.persistence.entity.VentaProducto;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;

import java.util.List;

@Mapper(componentModel = "spring")
public interface SaleItemMapper {

    @Mappings({
            @Mapping(source = "id.idProducto", target = "productId"),
            @Mapping(source = "cantidad", target = "quantity"),
            @Mapping(source = "precioUnitario", target = "unitPrice"),
            @Mapping(source = "subtotal", target = "subtotal")
    })
    SaleItem toSaleItem(VentaProducto ventaProducto);

    List<SaleItem> toSaleItems(List<VentaProducto> productos);

    @Mappings({
            @Mapping(source = "productId", target = "id.idProducto"),
            @Mapping(target = "id.idVenta", ignore = true),
            @Mapping(source = "quantity", target = "cantidad"),
            @Mapping(target = "precioUnitario", ignore = true),
            @Mapping(target = "subtotal", ignore = true),
            @Mapping(target = "venta", ignore = true),
            @Mapping(target = "producto", ignore = true)
    })
    VentaProducto toVentaProducto(SaleItem saleItem);
}
