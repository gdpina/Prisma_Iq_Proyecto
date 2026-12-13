package ec.edu.uce.comercial.prisma_iq.backup.application;

import ec.edu.uce.comercial.prisma_iq.backup.application.dto.RespaldoNegocioDto;
import ec.edu.uce.comercial.prisma_iq.backup.application.dto.ResultadoRestauracionDto;
import ec.edu.uce.comercial.prisma_iq.business.domain.model.Negocio;
import ec.edu.uce.comercial.prisma_iq.business.domain.model.Sucursal;
import ec.edu.uce.comercial.prisma_iq.business.domain.repository.NegocioRepository;
import ec.edu.uce.comercial.prisma_iq.business.domain.repository.SucursalRepository;
import ec.edu.uce.comercial.prisma_iq.catalog.domain.model.Producto;
import ec.edu.uce.comercial.prisma_iq.catalog.domain.repository.ProductoRepository;
import ec.edu.uce.comercial.prisma_iq.inventory.domain.model.Inventario;
import ec.edu.uce.comercial.prisma_iq.inventory.domain.repository.InventarioRepository;
import ec.edu.uce.comercial.prisma_iq.sales.domain.model.Venta;
import ec.edu.uce.comercial.prisma_iq.sales.domain.repository.VentaRepository;
import jakarta.transaction.Transactional;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;

/**
 * Servicio de aplicación que genera copias lógicas completas por negocio
 * y restaura datos de forma idempotente (verificando UUIDs para no duplicar registros).
 */
@Service
public class BackupService {

    private final NegocioRepository negocioRepository;
    private final SucursalRepository sucursalRepository;
    private final ProductoRepository productoRepository;
    private final InventarioRepository inventarioRepository;
    private final VentaRepository ventaRepository;

    public BackupService(
            NegocioRepository negocioRepository,
            SucursalRepository sucursalRepository,
            ProductoRepository productoRepository,
            InventarioRepository inventarioRepository,
            VentaRepository ventaRepository) {
        this.negocioRepository = negocioRepository;
        this.sucursalRepository = sucursalRepository;
        this.productoRepository = productoRepository;
        this.inventarioRepository = inventarioRepository;
        this.ventaRepository = ventaRepository;
    }

    // Exporta toda la información comercial vinculada a un businessId
    public RespaldoNegocioDto exportarRespaldo(UUID businessId) {
        Negocio negocio = negocioRepository.buscarPorId(businessId)
                .orElseThrow(() -> new IllegalArgumentException("Negocio no encontrado"));

        List<Sucursal> sucursales = sucursalRepository.listarPorNegocio(businessId);
        List<Producto> productos = productoRepository.listarPorNegocio(businessId);

        List<Inventario> inventarios = new ArrayList<>();
        List<Venta> ventas = new ArrayList<>();
        for (Sucursal suc : sucursales) {
            inventarios.addAll(inventarioRepository.listarPorSucursal(suc.getId()));
            ventas.addAll(ventaRepository.listarPorSucursal(suc.getId()));
        }

        return new RespaldoNegocioDto(
                "1.0",
                OffsetDateTime.now(ZoneId.of("America/Guayaquil")),
                businessId,
                negocio,
                sucursales,
                productos,
                inventarios,
                ventas);
    }

    // Restaura entidades faltantes a partir de un archivo de respaldo JSON
    @Transactional
    public ResultadoRestauracionDto restaurarRespaldo(RespaldoNegocioDto respaldo) {
        int sucCount = 0;
        int prodCount = 0;
        int invCount = 0;
        int ventCount = 0;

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
                if (inventarioRepository.buscarPorSucursalYProducto(i.getBranchId(), i.getProductId()).isEmpty()) {
                    inventarioRepository.guardar(i);
                    invCount++;
                }
            }
        }

        if (respaldo.ventas() != null) {
            for (Venta v : respaldo.ventas()) {
                if (!ventaRepository.existePorId(v.getId())) {
                    ventaRepository.guardarVenta(v);
                    ventCount++;
                }
            }
        }

        return new ResultadoRestauracionDto(
                respaldo.businessId(),
                sucCount,
                prodCount,
                invCount,
                ventCount,
                OffsetDateTime.now(ZoneId.of("America/Guayaquil")));
    }
}
