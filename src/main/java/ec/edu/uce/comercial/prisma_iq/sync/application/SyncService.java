package ec.edu.uce.comercial.prisma_iq.sync.application;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;

import ec.edu.uce.comercial.prisma_iq.inventory.application.InventoryService;
import ec.edu.uce.comercial.prisma_iq.inventory.domain.model.Inventario;
import ec.edu.uce.comercial.prisma_iq.sales.application.SalesService;
import ec.edu.uce.comercial.prisma_iq.sales.application.dto.RegistrarVentaDto;
import ec.edu.uce.comercial.prisma_iq.sales.domain.model.EstadoVenta;
import ec.edu.uce.comercial.prisma_iq.sales.domain.model.Venta;
import ec.edu.uce.comercial.prisma_iq.sync.application.dto.LoteSincronizacionDto;
import ec.edu.uce.comercial.prisma_iq.sync.application.dto.ResultadoSincronizacionDto;
import ec.edu.uce.comercial.prisma_iq.sync.application.dto.ResultadoSincronizacionDto.VentaRechazadaDto;
import ec.edu.uce.comercial.prisma_iq.sync.application.dto.ResumenConsultaRemotaDto;

/**
 * Servicio de aplicación encargado de procesar lotes offline de forma idempotente
 * y construir el resumen en tiempo real para dispositivos en modo consulta remota.
 */
@Service
public class SyncService {

    private final SalesService salesService;
    private final InventoryService inventoryService;

    public SyncService(SalesService salesService, InventoryService inventoryService) {
        this.salesService = salesService;
        this.inventoryService = inventoryService;
    }

    // Procesa venta por venta de forma aislada: si una falla, las demás se confirman igual
    public ResultadoSincronizacionDto sincronizarVentasOffline(LoteSincronizacionDto lote) {
        List<UUID> confirmados = new ArrayList<>();
        List<VentaRechazadaDto> rechazados = new ArrayList<>();

        for (RegistrarVentaDto item : lote.ventasPendientes()) {
            try {
                RegistrarVentaDto ventaOffline = new RegistrarVentaDto(
                        item.saleId(),
                        lote.businessId(),
                        lote.branchId(),
                        item.fechaHora(),
                        true,
                        item.items());

                Venta guardada = salesService.registrarVenta(ventaOffline);
                confirmados.add(guardada.getId());
            } catch (Exception ex) {
                rechazados.add(new VentaRechazadaDto(
                        item.saleId(),
                        ex.getMessage() != null ? ex.getMessage() : "Error al procesar la venta"));
            }
        }

        return new ResultadoSincronizacionDto(
                lote.ventasPendientes().size(),
                confirmados.size(),
                rechazados.size(),
                confirmados,
                rechazados,
                OffsetDateTime.now(ZoneId.of("America/Guayaquil")));
    }

    public ResumenConsultaRemotaDto obtenerResumenRemoto(UUID branchId) {
        List<Venta> todasLasVentas = salesService.listarPorSucursal(branchId);
        List<Inventario> inventarios = inventoryService.listarStockPorSucursal(branchId);

        List<Venta> completadas = todasLasVentas.stream()
                .filter(v -> v.getEstado() == EstadoVenta.COMPLETADA)
                .toList();

        BigDecimal montoTotal = completadas.stream()
                .map(Venta::getTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        int bajosDeStock = (int) inventarios.stream()
                .filter(i -> i.getStockActual() <= i.getStockMinimo())
                .count();

        List<Venta> ultimas20 = todasLasVentas.stream().limit(20).toList();

        return new ResumenConsultaRemotaDto(
                branchId,
                OffsetDateTime.now(ZoneId.of("America/Guayaquil")),
                completadas.size(),
                montoTotal,
                bajosDeStock,
                ultimas20,
                inventarios);
    }
}