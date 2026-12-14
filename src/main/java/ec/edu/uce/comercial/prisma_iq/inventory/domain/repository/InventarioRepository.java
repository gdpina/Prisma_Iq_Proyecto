package ec.edu.uce.comercial.prisma_iq.inventory.domain.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import ec.edu.uce.comercial.prisma_iq.inventory.domain.model.Inventario;

/**
 * Puerto del dominio para gestionar existencias por sucursal y producto.
 */
public interface InventarioRepository {

    void guardar(Inventario inventario);

    void actualizar(Inventario inventario);

    Optional<Inventario> buscarPorProductoYSucursal(UUID productId, UUID branchId);

    List<Inventario> listarPorSucursal(UUID branchId);
}