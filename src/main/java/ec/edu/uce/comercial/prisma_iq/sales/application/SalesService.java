package ec.edu.uce.comercial.prisma_iq.sales.application;

import jakarta.transaction.Transactional;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;

import ec.edu.uce.comercial.prisma_iq.inventory.application.InventoryService;
import ec.edu.uce.comercial.prisma_iq.inventory.application.dto.RegistrarMovimientoDto;
import ec.edu.uce.comercial.prisma_iq.inventory.domain.model.TipoMovimiento;
import ec.edu.uce.comercial.prisma_iq.sales.application.dto.ItemVentaDto;
import ec.edu.uce.comercial.prisma_iq.sales.application.dto.RegistrarEvidenciaDto;
import ec.edu.uce.comercial.prisma_iq.sales.application.dto.RegistrarVentaDto;
import ec.edu.uce.comercial.prisma_iq.sales.domain.model.DetalleVenta;
import ec.edu.uce.comercial.prisma_iq.sales.domain.model.EstadoVenta;
import ec.edu.uce.comercial.prisma_iq.sales.domain.model.Evidencia;
import ec.edu.uce.comercial.prisma_iq.sales.domain.model.Venta;
import ec.edu.uce.comercial.prisma_iq.sales.domain.repository.EvidenciaRepository;
import ec.edu.uce.comercial.prisma_iq.sales.domain.repository.VentaRepository;

/**
 * Servicio de aplicación que registra ventas de forma idempotente, descuenta existencias
 * en inventario, gestiona anulaciones y guarda evidencias comerciales.
 */
@Service
public class SalesService {

    private final VentaRepository ventaRepository;
    private final EvidenciaRepository evidenciaRepository;
    private final InventoryService inventoryService;

    public SalesService(
            VentaRepository ventaRepository,
            EvidenciaRepository evidenciaRepository,
            InventoryService inventoryService) {
        this.ventaRepository = ventaRepository;
        this.evidenciaRepository = evidenciaRepository;
        this.inventoryService = inventoryService;
    }

    // Registra la venta, guarda sus detalles y descuenta el stock una sola vez
    @Transactional
    public Venta registrarVenta(RegistrarVentaDto dto) {
        UUID saleId = (dto.saleId() != null) ? dto.saleId() : UUID.randomUUID();

        // Idempotencia: si la PWA reenvía una venta offline ya registrada, la devolvemos sin duplicar
        if (ventaRepository.existePorId(saleId)) {
            return ventaRepository.buscarPorId(saleId).orElseThrow();
        }

        OffsetDateTime fecha = (dto.fechaHora() != null)
                ? dto.fechaHora()
                : OffsetDateTime.now(ZoneId.of("America/Guayaquil"));

        BigDecimal total = BigDecimal.ZERO;
        for (ItemVentaDto item : dto.items()) {
            BigDecimal subtotal = item.precioUnitario().multiply(BigDecimal.valueOf(item.cantidad()));
            total = total.add(subtotal);
        }

        Venta venta = new Venta();
        venta.setId(saleId);
        venta.setBusinessId(dto.businessId());
        venta.setBranchId(dto.branchId());
        venta.setFechaHora(fecha);
        venta.setEstado(EstadoVenta.COMPLETADA);
        venta.setTotal(total);
        venta.setOrigenOffline(Boolean.TRUE.equals(dto.origenOffline()));
        ventaRepository.guardarVenta(venta);

        // Guardar cada detalle y descontar stock en el módulo inventory
        for (ItemVentaDto item : dto.items()) {
            DetalleVenta detalle = new DetalleVenta();
            detalle.setSaleId(saleId);
            detalle.setProductId(item.productId());
            detalle.setCantidad(item.cantidad());
            detalle.setPrecioUnitario(item.precioUnitario());
            ventaRepository.guardarDetalle(detalle);

            inventoryService.registrarMovimiento(new RegistrarMovimientoDto(
                    dto.businessId(),
                    dto.branchId(),
                    item.productId(),
                    TipoMovimiento.VENTA,
                    item.cantidad(),
                    null,
                    "Venta #" + saleId));
        }

        return venta;
    }

    // Anula una venta sin borrarla y reintegra las unidades al inventario
    @Transactional
    public Venta anularVenta(UUID saleId, String motivo) {
        Venta venta = ventaRepository.buscarPorId(saleId)
                .orElseThrow(() -> new IllegalArgumentException("Venta no encontrada"));

        if (venta.getEstado() == EstadoVenta.ANULADA) {
            return venta;
        }

        venta.setEstado(EstadoVenta.ANULADA);
        ventaRepository.actualizarVenta(venta);

        List<DetalleVenta> detalles = ventaRepository.listarDetallesPorVenta(saleId);
        for (DetalleVenta detalle : detalles) {
            inventoryService.registrarMovimiento(new RegistrarMovimientoDto(
                    venta.getBusinessId(),
                    venta.getBranchId(),
                    detalle.getProductId(),
                    TipoMovimiento.DEVOLUCION,
                    detalle.getCantidad(),
                    null,
                    "Anulación venta #" + saleId + ": " + motivo));
        }

        return venta;
    }

    @Transactional
    public Evidencia registrarEvidencia(RegistrarEvidenciaDto dto) {
        Evidencia evidencia = new Evidencia();
        evidencia.setBusinessId(dto.businessId());
        evidencia.setReferenciaId(dto.referenciaId());
        evidencia.setTipo(dto.tipo());
        evidencia.setDescripcion(dto.descripcion());
        evidencia.setArchivoUrl(dto.archivoUrl());
        evidencia.setFechaRegistro(OffsetDateTime.now(ZoneId.of("America/Guayaquil")));
        evidenciaRepository.guardar(evidencia);
        return evidencia;
    }

    public List<Venta> listarPorSucursal(UUID branchId) {
        return ventaRepository.listarPorSucursal(branchId);
    }

    public List<Evidencia> listarEvidencias(UUID referenciaId) {
        return evidenciaRepository.listarPorReferencia(referenciaId);
    }
}