package ec.edu.uce.comercial.prisma_iq.inventory.application;

import jakarta.transaction.Transactional;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;

import ec.edu.uce.comercial.prisma_iq.inventory.application.dto.RegistrarMovimientoDto;
import ec.edu.uce.comercial.prisma_iq.inventory.domain.model.Inventario;
import ec.edu.uce.comercial.prisma_iq.inventory.domain.model.Movimiento;
import ec.edu.uce.comercial.prisma_iq.inventory.domain.model.TipoMovimiento;
import ec.edu.uce.comercial.prisma_iq.inventory.domain.repository.InventarioRepository;
import ec.edu.uce.comercial.prisma_iq.inventory.domain.repository.MovimientoRepository;

/**
 * Servicio de aplicación que actualiza existencias y guarda el historial auditable.
 */
@Service
public class InventoryService {

    private final InventarioRepository inventarioRepository;
    private final MovimientoRepository movimientoRepository;

    public InventoryService(InventarioRepository inventarioRepository, MovimientoRepository movimientoRepository) {
        this.inventarioRepository = inventarioRepository;
        this.movimientoRepository = movimientoRepository;
    }

    // Registra el movimiento y actualiza el stock actual en la misma transacción
    @Transactional
    public Inventario registrarMovimiento(RegistrarMovimientoDto dto) {
        OffsetDateTime ahora = OffsetDateTime.now(ZoneId.of("America/Guayaquil"));

        Inventario inventario = inventarioRepository
                .buscarPorProductoYSucursal(dto.productId(), dto.branchId())
                .orElseGet(() -> {
                    Inventario nuevo = new Inventario();
                    nuevo.setBusinessId(dto.businessId());
                    nuevo.setBranchId(dto.branchId());
                    nuevo.setProductId(dto.productId());
                    nuevo.setStockActual(0);
                    nuevo.setStockMinimo(dto.stockMinimo() != null ? dto.stockMinimo() : 5);
                    nuevo.setUpdatedAt(ahora);
                    inventarioRepository.guardar(nuevo);
                    return nuevo;
                });

        int nuevoStock = calcularNuevoStock(inventario.getStockActual(), dto.tipo(), dto.cantidad());
        if (nuevoStock < 0) {
            throw new IllegalArgumentException("Stock insuficiente para realizar la operación");
        }

        inventario.setStockActual(nuevoStock);
        if (dto.stockMinimo() != null) {
            inventario.setStockMinimo(dto.stockMinimo());
        }
        inventario.setUpdatedAt(ahora);
        inventarioRepository.actualizar(inventario);

        // Guardar evidencia en tabla de auditoría
        Movimiento movimiento = new Movimiento();
        movimiento.setBusinessId(dto.businessId());
        movimiento.setBranchId(dto.branchId());
        movimiento.setProductId(dto.productId());
        movimiento.setTipo(dto.tipo());
        movimiento.setCantidad(dto.cantidad());
        movimiento.setObservacion(dto.observacion());
        movimiento.setFecha(ahora);
        movimientoRepository.guardar(movimiento);

        return inventario;
    }

    public List<Inventario> listarStockPorSucursal(UUID branchId) {
        return inventarioRepository.listarPorSucursal(branchId);
    }

    public List<Movimiento> listarMovimientosPorSucursal(UUID branchId) {
        return movimientoRepository.listarPorSucursal(branchId);
    }

    private int calcularNuevoStock(int stockActual, TipoMovimiento tipo, int cantidad) {
        return switch (tipo) {
            case ENTRADA, DEVOLUCION -> stockActual + cantidad;
            case VENTA, AJUSTE -> stockActual - cantidad;
        };
    }
}