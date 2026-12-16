package ec.edu.uce.comercial.prisma_iq.inventory.infraestructure.web;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ec.edu.uce.comercial.prisma_iq.auth.infraestructure.security.TenantAccessGuard;
import ec.edu.uce.comercial.prisma_iq.inventory.application.InventoryService;
import ec.edu.uce.comercial.prisma_iq.inventory.application.dto.RegistrarMovimientoDto;
import ec.edu.uce.comercial.prisma_iq.inventory.domain.model.Inventario;
import ec.edu.uce.comercial.prisma_iq.inventory.domain.model.Movimiento;

/**
 * Controlador REST para gestionar existencias y consultar movimientos de inventario.
 */
@RestController
@RequestMapping("/api/v1/inventario")
public class InventoryController {

    private final InventoryService inventoryService;
    private final TenantAccessGuard tenantAccessGuard;

    public InventoryController(InventoryService inventoryService, TenantAccessGuard tenantAccessGuard) {
        this.inventoryService = inventoryService;
        this.tenantAccessGuard = tenantAccessGuard;
    }

    @PostMapping("/movimientos")
    public ResponseEntity<Inventario> registrarMovimiento(
            @Valid @RequestBody RegistrarMovimientoDto dto,
            HttpServletRequest request) {
        tenantAccessGuard.validarAccesoNegocio(request, dto.businessId(), true);
        tenantAccessGuard.validarAccesoSucursal(request, dto.branchId(), true);
        return ResponseEntity.ok(inventoryService.registrarMovimiento(dto));
    }

    @GetMapping("/sucursal/{branchId}")
    public ResponseEntity<List<Inventario>> listarStock(
            @PathVariable UUID branchId,
            HttpServletRequest request) {
        tenantAccessGuard.validarAccesoSucursal(request, branchId, false);
        return ResponseEntity.ok(inventoryService.listarStockPorSucursal(branchId));
    }

    @GetMapping("/sucursal/{branchId}/movimientos")
    public ResponseEntity<List<Movimiento>> listarMovimientos(
            @PathVariable UUID branchId,
            HttpServletRequest request) {
        tenantAccessGuard.validarAccesoSucursal(request, branchId, false);
        return ResponseEntity.ok(inventoryService.listarMovimientosPorSucursal(branchId));
    }
}
