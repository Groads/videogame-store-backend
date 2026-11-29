
package com.tecnm.merida.videogame_store_backend.persistence;

import com.tecnm.merida.videogame_store_backend.domain.Sale;
import com.tecnm.merida.videogame_store_backend.domain.repository.SaleRepository;

import com.tecnm.merida.videogame_store_backend.persistence.crud.ClienteCrudRepository;
import com.tecnm.merida.videogame_store_backend.persistence.crud.ProductoCrudRepository;
import com.tecnm.merida.videogame_store_backend.persistence.crud.UsuarioCrudRepository;
import com.tecnm.merida.videogame_store_backend.persistence.crud.VentaCrudRepository;

import com.tecnm.merida.videogame_store_backend.persistence.entity.Cliente;
import com.tecnm.merida.videogame_store_backend.persistence.entity.Producto;
import com.tecnm.merida.videogame_store_backend.persistence.entity.Usuario;
import com.tecnm.merida.videogame_store_backend.persistence.entity.Venta;
import com.tecnm.merida.videogame_store_backend.persistence.entity.VentaProducto;

import com.tecnm.merida.videogame_store_backend.persistence.mapper.SaleMapper;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.StreamSupport;

@Repository
@Transactional(readOnly = true)
public class VentaRepository implements SaleRepository {

    private static final BigDecimal MAX_AMOUNT =
            new BigDecimal("9999999999.99");

    @Autowired
    private VentaCrudRepository ventaCrudRepository;

    @Autowired
    private ProductoCrudRepository productoCrudRepository;

    @Autowired
    private ClienteCrudRepository clienteCrudRepository;

    @Autowired
    private UsuarioCrudRepository usuarioCrudRepository;

    @Autowired
    private SaleMapper mapper;

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public List<Sale> getAll() {

        List<Venta> ventas = StreamSupport.stream(
                ventaCrudRepository.findAll().spliterator(),
                false
        ).toList();

        return mapper.toSales(ventas);
    }

    @Override
    public Optional<Sale> getSale(int saleId) {

        return ventaCrudRepository.findById(saleId)
                .map(mapper::toSale);
    }

    @Override
    public List<Sale> getByClient(int clientId) {

        return mapper.toSales(
                ventaCrudRepository.findByIdCliente(clientId)
        );
    }

    @Override
    public List<Sale> getByUser(int userId) {

        return mapper.toSales(
                ventaCrudRepository.findByIdUsuario(userId)
        );
    }

    @Override
    @Transactional
    public Sale save(Sale sale, String username) {

        // 1. Validate the client.
        Cliente cliente = clienteCrudRepository
                .findById(sale.getClientId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Client not found"
                ));

        if (!Boolean.TRUE.equals(cliente.getEstado())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Client is inactive"
            );
        }

        // 2. Retrieve the authenticated user.
        Usuario usuario = usuarioCrudRepository
                .findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "Authenticated user is not registered"
                ));

        if (!Boolean.TRUE.equals(usuario.getEstado())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "User is inactive"
            );
        }

        // 3. Convert the domain model into a JPA entity.
        Venta venta = mapper.toVenta(sale);

        venta.setIdVenta(null);
        venta.setIdCliente(cliente.getIdCliente());
        venta.setIdUsuario(usuario.getIdUsuario());
        venta.setFecha(LocalDateTime.now());
        venta.setEstado(true);

        BigDecimal total = BigDecimal.ZERO;

        // 4. Process products in a consistent order.
        List<VentaProducto> detalles = venta.getProductos()
                .stream()
                .sorted(Comparator.comparing(
                        detalle -> detalle.getId().getIdProducto()
                ))
                .toList();

        for (VentaProducto detalle : detalles) {

            Integer productId =
                    detalle.getId().getIdProducto();

            // 5. Lock and retrieve the product.
            Producto producto = productoCrudRepository
                    .findByIdForUpdate(productId)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Product not found: " + productId
                    ));

            if (!Boolean.TRUE.equals(producto.getEstado())) {

                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Product is inactive: " + productId
                );
            }

            Integer cantidad = detalle.getCantidad();

            // 6. Validate available stock.
            if (producto.getStock() < cantidad) {

                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Insufficient stock for product: "
                                + productId
                );
            }

            // 7. Calculate the subtotal.
            BigDecimal precioUnitario = producto.getPrecio();

            BigDecimal subtotal = precioUnitario.multiply(
                    BigDecimal.valueOf(cantidad)
            );

            if (subtotal.compareTo(MAX_AMOUNT) > 0) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Subtotal exceeds the allowed amount"
                );
            }

            // 8. Configure master-detail relationships.
            detalle.setVenta(venta);
            detalle.setProducto(producto);

            detalle.setPrecioUnitario(precioUnitario);
            detalle.setSubtotal(subtotal);

            // 9. Update the managed product entity.
            producto.setStock(
                    producto.getStock() - cantidad
            );

            // 10. Accumulate the sale total.
            total = total.add(subtotal);
        }

        if (total.compareTo(MAX_AMOUNT) > 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Sale total exceeds the allowed amount"
            );
        }

        venta.setTotal(total);

        // 11. Save the master and cascade its details.
        Venta ventaGuardada = ventaCrudRepository.save(venta);

        // 12. Synchronize all changes with PostgreSQL.
        entityManager.flush();

        // 13. Return the completed sale.
        return mapper.toSale(ventaGuardada);
    }
}
