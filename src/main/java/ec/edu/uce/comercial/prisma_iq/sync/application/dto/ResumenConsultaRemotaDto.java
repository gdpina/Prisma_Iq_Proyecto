package ec.edu.uce.comercial.prisma_iq.sync.application.dto;

import ec.edu.uce.comercial.prisma_iq.inventory.domain.model.Inventario;
import ec.edu.uce.comercial.prisma_iq.sales.domain.model.Venta;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

/**
 * DTO de salida para el modo 'Consulta Remota' (propietario revisando desde su celular o PC).
 * Muestra las operaciones confirmadas, el stock actual y la fecha de actualización.
 */
public record ResumenConsultaRemotaDto(
    UUID branchId,
    OffsetDateTime ultimaActualizacion,
    int totalVentasConfirmadas,
    BigDecimal montoTotalVentas,
    int productosBajoStockMinimo,
    List<Venta> ultimasVentas,
    List<Inventario> estadoInventario
) {}