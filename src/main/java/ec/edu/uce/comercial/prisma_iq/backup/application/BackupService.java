package ec.edu.uce.comercial.prisma_iq.backup.application;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.springframework.stereotype.Service;

import ec.edu.uce.comercial.prisma_iq.backup.application.dto.RespaldoNegocioDto;
import ec.edu.uce.comercial.prisma_iq.backup.application.dto.ResultadoRestauracionDto;
import ec.edu.uce.comercial.prisma_iq.business.domain.model.Negocio;
import ec.edu.uce.comercial.prisma_iq.business.domain.model.Sucursal;
import ec.edu.uce.comercial.prisma_iq.business.domain.repository.NegocioRepository;
import ec.edu.uce.comercial.prisma_iq.business.domain.repository.SucursalRepository;
import ec.edu.uce.comercial.prisma_iq.catalog.domain.model.Producto;
import ec.edu.uce.comercial.prisma_iq.catalog.domain.repository.ProductoRepository;
import ec.edu.uce.comercial.prisma_iq.inventory.application.InventoryService;
import ec.edu.uce.comercial.prisma_iq.inventory.domain.model.Inventario;
import ec.edu.uce.comercial.prisma_iq.inventory.domain.model.Movimiento;
import ec.edu.uce.comercial.prisma_iq.inventory.domain.repository.InventarioRepository;
import ec.edu.uce.comercial.prisma_iq.sales.domain.model.DetalleVenta;
import ec.edu.uce.comercial.prisma_iq.sales.domain.model.Venta;
import ec.edu.uce.comercial.prisma_iq.sales.domain.repository.VentaRepository;

/**
 * Servicio de aplicación que genera copias lógicas completas por negocio
 * y restaura datos de forma idempotente (verificando UUIDs para no duplicar registros).
 */
@Service
public class BackupService {

    @PersistenceContext
    private EntityManager entityManager;

    private final NegocioRepository negocioRepository;
    private final SucursalRepository sucursalRepository;
    private final ProductoRepository productoRepository;
    private final InventarioRepository inventarioRepository;
    private final InventoryService inventoryService;
    private final VentaRepository ventaRepository;

    public BackupService(
            NegocioRepository negocioRepository,
            SucursalRepository sucursalRepository,
            ProductoRepository productoRepository,
            InventarioRepository inventarioRepository,
            InventoryService inventoryService,
            VentaRepository ventaRepository) {
        this.negocioRepository = negocioRepository;
        this.sucursalRepository = sucursalRepository;
        this.productoRepository = productoRepository;
        this.inventarioRepository = inventarioRepository;
        this.inventoryService = inventoryService;
        this.ventaRepository = ventaRepository;
    }

    // Exporta toda la información comercial vinculada a un businessId
    public RespaldoNegocioDto exportarRespaldo(UUID businessId) {
        Negocio negocio = negocioRepository.buscarPorId(businessId)
                .orElseThrow(() -> new IllegalArgumentException("Negocio no encontrado"));

        List<Sucursal> sucursales = sucursalRepository.listarPorNegocio(businessId);
        List<Producto> productos = productoRepository.listarPorNegocio(businessId);

        List<Inventario> inventarios = new ArrayList<>();
        List<Movimiento> movimientos = new ArrayList<>();
        List<Venta> ventas = new ArrayList<>();
        List<DetalleVenta> detallesVenta = new ArrayList<>();

        for (Sucursal suc : sucursales) {
            inventarios.addAll(inventarioRepository.listarPorSucursal(suc.getId()));
            movimientos.addAll(inventoryService.listarMovimientosPorSucursal(suc.getId()));
            List<Venta> ventasSucursal = ventaRepository.listarPorSucursal(suc.getId());
            ventas.addAll(ventasSucursal);
            for (Venta v : ventasSucursal) {
                detallesVenta.addAll(ventaRepository.listarDetallesPorVenta(v.getId()));
            }
        }

        return new RespaldoNegocioDto(
                "2.0",
                OffsetDateTime.now(ZoneId.of("America/Guayaquil")),
                businessId,
                negocio,
                sucursales,
                productos,
                inventarios,
                movimientos,
                ventas,
                detallesVenta);
    }

    // Restaura entidades faltantes a partir de un archivo de respaldo JSON
    @Transactional
    public ResultadoRestauracionDto restaurarRespaldo(RespaldoNegocioDto respaldo) {
        int sucCount = 0;
        int prodCount = 0;
        int invCount = 0;
        int movCount = 0;
        int ventCount = 0;
        int detCount = 0;

        if (negocioRepository.buscarPorId(respaldo.businessId()).isEmpty() && respaldo.negocio() != null) {
            negocioRepository.guardar(respaldo.negocio());
        }

        if (respaldo.sucursales() != null) {
            for (Sucursal s : respaldo.sucursales()) {
                if (sucursalRepository.buscarPorId(s.getId()).isEmpty()) {
                    sucursalRepository.guardar(s);
                    sucCount++;
                }
            }
        }

        if (respaldo.productos() != null) {
            for (Producto p : respaldo.productos()) {
                if (productoRepository.buscarPorId(p.getId()).isEmpty()) {
                    productoRepository.guardar(p);
                    prodCount++;
                }
            }
        }

        if (respaldo.inventarios() != null) {
            for (Inventario i : respaldo.inventarios()) {
                if (inventarioRepository.buscarPorProductoYSucursal(i.getProductId(), i.getBranchId()).isEmpty()) {
                    inventarioRepository.guardar(i);
                    invCount++;
                }
            }
        }

        if (respaldo.movimientos() != null && respaldo.sucursales() != null) {
            Set<UUID> movimientosExistentes = new HashSet<>();
            for (Sucursal suc : respaldo.sucursales()) {
                inventoryService.listarMovimientosPorSucursal(suc.getId())
                        .forEach(m -> movimientosExistentes.add(m.getId()));
            }
            for (Movimiento m : respaldo.movimientos()) {
                if (!movimientosExistentes.contains(m.getId())) {
                    entityManager.persist(m);
                    movCount++;
                }
            }
        }

        Set<UUID> ventasNuevas = new HashSet<>();
        if (respaldo.ventas() != null) {
            for (Venta v : respaldo.ventas()) {
                if (!ventaRepository.existePorId(v.getId())) {
                    ventaRepository.guardarVenta(v);
                    ventasNuevas.add(v.getId());
                    ventCount++;
                }
            }
        }

        if (respaldo.detallesVenta() != null) {
            for (DetalleVenta d : respaldo.detallesVenta()) {
                if (ventasNuevas.contains(d.getSaleId())) {
                    ventaRepository.guardarDetalle(d);
                    detCount++;
                }
            }
        }

        return new ResultadoRestauracionDto(
                respaldo.businessId(),
                sucCount,
                prodCount,
                invCount,
                movCount,
                ventCount,
                detCount,
                OffsetDateTime.now(ZoneId.of("America/Guayaquil")));
    }
}