package ec.edu.uce.comercial.prisma_iq.backup.infraestructure.web;

import ec.edu.uce.comercial.prisma_iq.backup.application.BackupService;
import ec.edu.uce.comercial.prisma_iq.backup.application.dto.RespaldoNegocioDto;
import ec.edu.uce.comercial.prisma_iq.backup.application.dto.ResultadoRestauracionDto;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controlador REST para exportar copias de seguridad lógicas y restaurar datos comerciales.
 */
@RestController
@RequestMapping("/api/v1/respaldos")
public class BackupController {

    private final BackupService backupService;

    public BackupController(BackupService backupService) {
        this.backupService = backupService;
    }

    // Descarga el respaldo completo del negocio en formato JSON
    @GetMapping("/negocio/{businessId}/exportar")
    public ResponseEntity<RespaldoNegocioDto> exportar(@PathVariable UUID businessId) {
        return ResponseEntity.ok(backupService.exportarRespaldo(businessId));
    }

    // Restaura registros faltantes desde un JSON de respaldo
    @PostMapping("/restaurar")
    public ResponseEntity<ResultadoRestauracionDto> restaurar(@RequestBody RespaldoNegocioDto respaldo) {
        return ResponseEntity.ok(backupService.restaurarRespaldo(respaldo));
    }
}