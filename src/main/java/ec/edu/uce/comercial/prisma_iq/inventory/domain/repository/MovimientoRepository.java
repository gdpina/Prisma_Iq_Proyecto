package ec.edu.uce.comercial.prisma_iq.inventory.domain.repository;

import java.util.List;
import java.util.UUID;

import ec.edu.uce.comercial.prisma_iq.inventory.domain.model.Movimiento;

/**
 * Puerto del dominio para registrar y consultar el historial de movimientos de stock.
 */
public interface MovimientoRepository {

    void guardar(Movimiento movimiento);
    
    List<Movimiento> listarPorSucursal(UUID branchId);
}
