package ec.edu.uce.comercial.prisma_iq.ai.application;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Service;

import ec.edu.uce.comercial.prisma_iq.ai.application.dto.PedirPronosticoPublicoDto;
import ec.edu.uce.comercial.prisma_iq.ai.application.dto.RespuestaPronosticoDto;
import ec.edu.uce.comercial.prisma_iq.ai.application.dto.SolicitudFastApiPronosticoDto;
import ec.edu.uce.comercial.prisma_iq.ai.application.dto.VentaDiariaIaDto;
import ec.edu.uce.comercial.prisma_iq.ai.domain.port.AiForecastClientPort;
import ec.edu.uce.comercial.prisma_iq.inventory.domain.model.Inventario;
import ec.edu.uce.comercial.prisma_iq.inventory.domain.model.Movimiento;
import ec.edu.uce.comercial.prisma_iq.inventory.domain.repository.InventarioRepository;
import ec.edu.uce.comercial.prisma_iq.inventory.domain.repository.MovimientoRepository;
import ec.edu.uce.comercial.prisma_iq.sales.domain.model.DetalleVenta;
import ec.edu.uce.comercial.prisma_iq.sales.domain.model.EstadoVenta;
import ec.edu.uce.comercial.prisma_iq.sales.domain.model.Venta;
import ec.edu.uce.comercial.prisma_iq.sales.domain.repository.VentaRepository;

@Service
public class AiForecastService {

    private final InventarioRepository inventarioRepository;
    private final MovimientoRepository movimientoRepository;
    private final VentaRepository ventaRepository;
    private final AiForecastClientPort aiForecastClientPort;

    public AiForecastService(
            InventarioRepository inventarioRepository,
            MovimientoRepository movimientoRepository,
            VentaRepository ventaRepository,
            AiForecastClientPort aiForecastClientPort) {
        this.inventarioRepository = inventarioRepository;
        this.movimientoRepository = movimientoRepository;
        this.ventaRepository = ventaRepository;
        this.aiForecastClientPort = aiForecastClientPort;
    }

    public RespuestaPronosticoDto obtenerPronostico(PedirPronosticoPublicoDto dto) {
        return generarPronostico(dto.businessId(), dto.branchId(), dto.productId(), dto.horizonDays());
    }

    public RespuestaPronosticoDto generarPronostico(PedirPronosticoPublicoDto dto) {
        return generarPronostico(dto.businessId(), dto.branchId(), dto.productId(), dto.horizonDays());
    }

    public RespuestaPronosticoDto generarPronostico(
            UUID businessId, UUID branchId, UUID productId, int horizonDays) {

        ZoneId zonaEcuador = ZoneId.of("America/Guayaquil");
        LocalDate hoy = LocalDate.now(zonaEcuador);
        LocalDate inicioVentana = hoy.minusDays(29);

        Inventario inv = inventarioRepository.buscarPorProductoYSucursal(productId, branchId)
                .orElse(null);
        int stockActual = inv != null ? inv.getStockActual() : 0;
        int stockMinimo = inv != null ? inv.getStockMinimo() : 5;

        // 1. Agrupar ventas COMPLETADAS (excluyendo ANULADAS)
        List<Venta> ventasSucursal = ventaRepository.listarPorSucursal(branchId);
        Map<LocalDate, Integer> ventasPorDia = new HashMap<>();

        for (Venta v : ventasSucursal) {
            if (v.getEstado() != EstadoVenta.COMPLETADA || !v.getBusinessId().equals(businessId)) {
                continue;
            }
            LocalDate fechaVenta = v.getFechaHora().atZoneSameInstant(zonaEcuador).toLocalDate();
            if (fechaVenta.isBefore(inicioVentana) || fechaVenta.isAfter(hoy)) {
                continue;
            }
            List<DetalleVenta> detalles = ventaRepository.listarDetallesPorVenta(v.getId());
            for (DetalleVenta det : detalles) {
                if (det.getProductId().equals(productId)) {
                    ventasPorDia.merge(fechaVenta, det.getCantidad(), Integer::sum);
                }
            }
        }

        // 2. Reconstruir stock al cierre de cada día retrocediendo desde stockActual
        List<Movimiento> movimientos = movimientoRepository.listarPorSucursal(branchId).stream()
                .filter(m -> m.getProductId().equals(productId))
                .sorted(Comparator.comparing(Movimiento::getFecha).reversed())
                .toList();

        Map<LocalDate, Integer> deltaNetoPorDia = new HashMap<>();
        for (Movimiento mov : movimientos) {
            LocalDate fechaMov = mov.getFecha().atZoneSameInstant(zonaEcuador).toLocalDate();
            int signo = switch (mov.getTipo()) {
                case ENTRADA, DEVOLUCION -> mov.getCantidad();
                case VENTA, AJUSTE -> -mov.getCantidad();
            };
            deltaNetoPorDia.merge(fechaMov, signo, Integer::sum);
        }

        Map<LocalDate, Integer> stockCierrePorDia = new HashMap<>();
        int stockCursor = stockActual;
        for (LocalDate d = hoy; !d.isBefore(inicioVentana); d = d.minusDays(1)) {
            stockCierrePorDia.put(d, Math.max(0, stockCursor));
            stockCursor -= deltaNetoPorDia.getOrDefault(d, 0);
        }

        // 3. Serie diaria continua con distinción real entre 0 ventas y quiebre de stock
        List<VentaDiariaIaDto> dailySales = new ArrayList<>();
        for (LocalDate d = inicioVentana; !d.isAfter(hoy); d = d.plusDays(1)) {
            int qty = ventasPorDia.getOrDefault(d, 0);
            int stockFinDia = stockCierrePorDia.getOrDefault(d, stockActual);
            boolean huboStockout = (stockFinDia <= 0);
            dailySales.add(new VentaDiariaIaDto(d, qty, huboStockout));
        }

        SolicitudFastApiPronosticoDto request = new SolicitudFastApiPronosticoDto(
                businessId, branchId, productId, horizonDays, stockActual, stockMinimo, dailySales);

        return aiForecastClientPort.predecirDemanda(request);
    }
}