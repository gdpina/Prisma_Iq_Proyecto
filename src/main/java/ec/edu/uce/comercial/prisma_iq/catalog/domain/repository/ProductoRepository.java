package ec.edu.uce.comercial.prisma_iq.catalog.domain.repository;

import ec.edu.uce.comercial.prisma_iq.catalog.domain.model.Producto;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Puerto del dominio para gestionar la persistencia de productos del catálogo.
 */
public interface ProductoRepository {

    void guardar(Producto producto);

    Optional<Producto> buscarPorId(UUID id);

    List<Producto> listarPorNegocio(UUID businessId);
    
    List<Producto> buscarPorTexto(UUID businessId, String termino);
}