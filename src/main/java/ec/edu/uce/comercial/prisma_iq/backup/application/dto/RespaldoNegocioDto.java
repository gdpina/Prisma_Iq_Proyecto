package ec.edu.uce.comercial.prisma_iq.backup.application.dto;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import ec.edu.uce.comercial.prisma_iq.business.domain.model.Negocio;
import ec.edu.uce.comercial.prisma_iq.business.domain.model.Sucursal;
import ec.edu.uce.comercial.prisma_iq.catalog.domain.model.Producto;
import ec.edu.uce.comercial.prisma_iq.inventory.domain.model.Inventario;
import ec.edu.uce.comercial.prisma_iq.inventory.domain.model.Movimiento;
import ec.edu.uce.comercial.prisma_iq.sales.domain.model.DetalleVenta;
import ec.edu.uce.comercial.prisma_iq.sales.domain.model.Venta;

/**
 * DTO contenedor que empaqueta toda la información comercial de un negocio
 * para exportación, auditoría o restauración ante pérdida de dispositivo.
 */
public record RespaldoNegocioDto(
    String version,
    OffsetDateTime fechaExportacion,
    UUID businessId,
    Negocio negocio,
    List<Sucursal> sucursales,
    List<Producto> productos,
    List<Inventario> inventarios,
    List<Movimiento> movimientos,
    List<Venta> ventas,
    List<DetalleVenta> detallesVenta
) {}