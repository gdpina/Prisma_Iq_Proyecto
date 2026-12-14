package ec.edu.uce.comercial.prisma_iq.catalog.domain.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import ec.edu.uce.comercial.prisma_iq.catalog.domain.model.Producto;

/**
 * Puerto del dominio para gestionar la persistencia de productos del catálogo.
 */
public interface ProductoRepository {
    void guardar(Producto producto);
    Optional<Producto> buscarPorId(UUID id);
    Optional<Producto> buscarPorSku(UUID businessId, String sku);
    List<Producto> listarPorNegocio(UUID businessId);
}