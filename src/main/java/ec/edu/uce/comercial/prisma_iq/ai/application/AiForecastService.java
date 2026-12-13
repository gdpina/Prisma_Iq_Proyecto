package ec.edu.uce.comercial.prisma_iq.ai.application;

import ec.edu.uce.comercial.prisma_iq.ai.application.dto.PedirPronosticoPublicoDto;
import ec.edu.uce.comercial.prisma_iq.ai.application.dto.RespuestaPronosticoDto;
import ec.edu.uce.comercial.prisma_iq.ai.application.dto.SolicitudFastApiPronosticoDto;
import ec.edu.uce.comercial.prisma_iq.ai.application.dto.VentaDiariaIaDto;
import ec.edu.uce.comercial.prisma_iq.ai.domain.port.AiForecastClientPort;
import ec.edu.uce.comercial.prisma_iq.inventory.domain.model.Inventario;
import ec.edu.uce.comercial.prisma_iq.inventory.domain.repository.InventarioRepository;
import ec.edu.uce.comercial.prisma_iq.sales.domain.model.DetalleVenta;
import ec.edu.uce.comercial.prisma_iq.sales.domain.model.EstadoVenta;
import ec.edu.uce.comercial.prisma_iq.sales.domain.model.Venta;
import ec.edu.uce.comercial.prisma_iq.sales.domain.repository.VentaRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.springframework.stereotype.Service;

/**
 * Orquesta la recopilación de stock y ventas históricas desde PostgreSQL
 * y solicita el pronóstico al servicio de IA de Fabricio.
 */
@Service
public class AiForecastService {

    private final InventarioRepository inventarioRepository;
    private final VentaRepository ventaRepository;
    private final AiForecastClientPort aiForecastClient;

    public AiForecastService(
            InventarioRepository inventarioRepository,
            VentaRepository ventaRepository,
            AiForecastClientPort aiForecastClient) {
        this.inventarioRepository = inventarioRepository;
        this.ventaRepository = ventaRepository;
        this.aiForecastClient = aiForecastClient;
    }

    public RespuestaPronosticoDto obtenerPronostico(PedirPronosticoPublicoDto req) {
        // 1. Obtener stock actual y mínimo del producto en la sucursal
        Inventario inv = inventarioRepository
                .buscarPorSucursalYProducto(req.branchId(), req.productId())
                .orElseThrow(() -> new IllegalArgumentException("El producto no tiene inventario en esta sucursal"));

        // 2. Agrupar ventas históricas COMPLETADAS por fecha comercial (excluyendo ANULADAS)
        Map<LocalDate, Integer> ventasPorDia = new TreeMap<>();
        List<Venta> ventasSucursal = ventaRepository.listarPorSucursal(req.branchId());

        for (Venta venta : ventasSucursal) {
            if (venta.getEstado() != EstadoVenta.COMPLETADA) continue;

            LocalDate fechaVenta = venta.getFechaHora().toLocalDate();
            List<DetalleVenta> detalles = ventaRepository.listarDetallesPorVenta(venta.getId());

            for (DetalleVenta det : detalles) {
                if (det.getProductId().equals(req.productId())) {
                    ventasPorDia.merge(fechaVenta, det.getCantidad(), Integer::sum);
                }
            }
        }

        // 3. Transformar el historial al formato diario que espera FastAPI
        boolean sinStockActual = inv.getStockActual() <= 0;
        List<VentaDiariaIaDto> historialDiario = ventasPorDia.entrySet().stream()
                .map(entry -> new VentaDiariaIaDto(entry.getKey(), entry.getValue(), sinStockActual))
                .toList();

        // 4. Armar el contrato JSON y enviarlo a FastAPI
        SolicitudFastApiPronosticoDto payload = new SolicitudFastApiPronosticoDto(
                req.businessId(),
                req.branchId(),
                req.productId(),
                req.horizonDays(),
                inv.getStockActual(),
                inv.getStockMinimo(),
                historialDiario);

        return aiForecastClient.predecirDemanda(payload);
    }
}