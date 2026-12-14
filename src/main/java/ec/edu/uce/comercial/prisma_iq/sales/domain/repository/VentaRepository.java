package ec.edu.uce.comercial.prisma_iq.sales.domain.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import ec.edu.uce.comercial.prisma_iq.sales.domain.model.DetalleVenta;
import ec.edu.uce.comercial.prisma_iq.sales.domain.model.Venta;

/**
 * Puerto del dominio para persistir y consultar ventas y sus detalles.
 */
public interface VentaRepository {
    
    void guardarVenta(Venta venta);
    void actualizarVenta(Venta venta);
    void guardarDetalle(DetalleVenta detalle);
    boolean existePorId(UUID saleId);
    Optional<Venta> buscarPorId(UUID saleId);
    List<DetalleVenta> listarDetallesPorVenta(UUID saleId);
    List<Venta> listarPorSucursal(UUID branchId);
}