package ec.edu.uce.comercial.prisma_iq.inventory.domain.repository;

import ec.edu.uce.comercial.prisma_iq.inventory.domain.model.Inventario;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Puerto del dominio para gestionar existencias por sucursal y producto.
 */
public interface InventarioRepository {

    void guardar(Inventario inventario);

    void actualizar(Inventario inventario);

    Optional<Inventario> buscarPorSucursalYProducto(UUID branchId, UUID productId);
    
    List<Inventario> listarPorSucursal(UUID branchId);
}