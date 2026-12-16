package ec.edu.uce.comercial.prisma_iq.sales.infraestructure.web;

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
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import ec.edu.uce.comercial.prisma_iq.auth.infraestructure.security.TenantAccessGuard;
import ec.edu.uce.comercial.prisma_iq.sales.application.SalesService;
import ec.edu.uce.comercial.prisma_iq.sales.application.dto.RegistrarEvidenciaDto;
import ec.edu.uce.comercial.prisma_iq.sales.application.dto.RegistrarVentaDto;
import ec.edu.uce.comercial.prisma_iq.sales.domain.model.Evidencia;
import ec.edu.uce.comercial.prisma_iq.sales.domain.model.Venta;

/**
 * Controlador REST para registrar ventas, anular operaciones y adjuntar evidencias.
 */
@RestController
@RequestMapping("/api/v1/ventas")
public class SalesController {

    private final SalesService salesService;
    private final TenantAccessGuard tenantAccessGuard;

    public SalesController(SalesService salesService, TenantAccessGuard tenantAccessGuard) {
        this.salesService = salesService;
        this.tenantAccessGuard = tenantAccessGuard;
    }

    @PostMapping
    public ResponseEntity<Venta> registrar(
            @Valid @RequestBody RegistrarVentaDto dto,
            HttpServletRequest request) {
        tenantAccessGuard.validarAccesoNegocio(request, dto.businessId(), true);
        tenantAccessGuard.validarAccesoSucursal(request, dto.branchId(), true);
        return ResponseEntity.ok(salesService.registrarVenta(dto));
    }

    @RequestMapping(value = "/{saleId}/anular", method = {RequestMethod.PATCH, RequestMethod.POST})
    public ResponseEntity<Venta> anular(
            @PathVariable UUID saleId,
            @RequestParam(defaultValue = "Anulación solicitada en caja") String motivo,
            HttpServletRequest request) {
        tenantAccessGuard.validarAccesoVenta(request, saleId, true);
        return ResponseEntity.ok(salesService.anularVenta(saleId, motivo));
    }

    @GetMapping("/sucursal/{branchId}")
    public ResponseEntity<List<Venta>> listarPorSucursal(
            @PathVariable UUID branchId,
            HttpServletRequest request) {
        tenantAccessGuard.validarAccesoSucursal(request, branchId, false);
        return ResponseEntity.ok(salesService.listarPorSucursal(branchId));
    }

    @PostMapping("/evidencias")
    public ResponseEntity<Evidencia> registrarEvidencia(
            @Valid @RequestBody RegistrarEvidenciaDto dto,
            HttpServletRequest request) {
        tenantAccessGuard.validarAccesoNegocio(request, dto.businessId(), true);
        return ResponseEntity.ok(salesService.registrarEvidencia(dto));
    }

    @GetMapping("/{referenciaId}/evidencias")
    public ResponseEntity<List<Evidencia>> listarEvidencias(
            @PathVariable UUID referenciaId,
            HttpServletRequest request) {
        tenantAccessGuard.validarAccesoVenta(request, referenciaId, false);
        return ResponseEntity.ok(salesService.listarEvidencias(referenciaId));
    }
}