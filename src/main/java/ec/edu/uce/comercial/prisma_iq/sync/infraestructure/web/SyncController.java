package ec.edu.uce.comercial.prisma_iq.sync.infraestructure.web;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ec.edu.uce.comercial.prisma_iq.auth.infraestructure.security.TenantAccessGuard;
import ec.edu.uce.comercial.prisma_iq.sync.application.SyncService;
import ec.edu.uce.comercial.prisma_iq.sync.application.dto.LoteSincronizacionDto;
import ec.edu.uce.comercial.prisma_iq.sync.application.dto.ResultadoSincronizacionDto;
import ec.edu.uce.comercial.prisma_iq.sync.application.dto.ResumenConsultaRemotaDto;


/**
 * Controlador REST que atiende la sincronización offline de la caja principal
 * y las consultas remotas desde otros dispositivos autorizados.
 */
@RestController
@RequestMapping("/api/v1/sync")
public class SyncController {

    private final SyncService syncService;
    private final TenantAccessGuard tenantAccessGuard;

    public SyncController(SyncService syncService, TenantAccessGuard tenantAccessGuard) {
        this.syncService = syncService;
        this.tenantAccessGuard = tenantAccessGuard;
    }

    // Endpoint POST /api/v1/sync/ventas (envío de lote offline desde la PWA)
    @PostMapping("/ventas")
    public ResponseEntity<ResultadoSincronizacionDto> sincronizarVentas(
            @Valid @RequestBody LoteSincronizacionDto lote,
            HttpServletRequest request) {
        tenantAccessGuard.validarAccesoNegocio(request, lote.businessId(), true);
        tenantAccessGuard.validarAccesoSucursal(request, lote.branchId(), true);
        return ResponseEntity.ok(syncService.sincronizarVentasOffline(lote));
    }

    // Endpoint GET /api/v1/sync/consulta-remota/{branchId} (vista remota para celular/PC)
    @GetMapping("/consulta-remota/{branchId}")
    public ResponseEntity<ResumenConsultaRemotaDto> consultarRemoto(
            @PathVariable UUID branchId,
            HttpServletRequest request) {
        tenantAccessGuard.validarAccesoSucursal(request, branchId, false);
        return ResponseEntity.ok(syncService.obtenerResumenRemoto(branchId));
    }
}