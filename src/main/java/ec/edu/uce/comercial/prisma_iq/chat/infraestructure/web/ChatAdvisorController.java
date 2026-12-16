package ec.edu.uce.comercial.prisma_iq.chat.infraestructure.web;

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
import ec.edu.uce.comercial.prisma_iq.chat.application.ChatAdvisorService;
import ec.edu.uce.comercial.prisma_iq.chat.application.dto.PedirAsesoriaPublicaDto;
import ec.edu.uce.comercial.prisma_iq.chat.application.dto.RespuestaFastApiAsesorDto;
import ec.edu.uce.comercial.prisma_iq.chat.domain.model.ConsultaAsesor;

/**
 * Controlador REST para el chat comercial inteligente y el reporte de demanda insatisfecha.
 */
@RestController
@RequestMapping("/api/v1/chat")
public class ChatAdvisorController {

    private final ChatAdvisorService chatAdvisorService;
    private final TenantAccessGuard tenantAccessGuard;

    public ChatAdvisorController(ChatAdvisorService chatAdvisorService, TenantAccessGuard tenantAccessGuard) {
        this.chatAdvisorService = chatAdvisorService;
        this.tenantAccessGuard = tenantAccessGuard;
    }

    // Canal "public" es libre para clientes; canal "staff" exige token JWT del mismo negocio
    @PostMapping("/asesor")
    public ResponseEntity<RespuestaFastApiAsesorDto> consultar(
            @Valid @RequestBody PedirAsesoriaPublicaDto request,
            HttpServletRequest httpRequest) {
        if ("staff".equalsIgnoreCase(request.channel())) {
            tenantAccessGuard.validarAccesoNegocio(httpRequest, request.businessId(), false);
        }
        return ResponseEntity.ok(chatAdvisorService.procesarConsulta(request));
    }

    @GetMapping("/sucursal/{branchId}/historial")
    public ResponseEntity<List<ConsultaAsesor>> historial(
            @PathVariable UUID branchId,
            HttpServletRequest httpRequest) {
        tenantAccessGuard.validarAccesoSucursal(httpRequest, branchId, false);
        return ResponseEntity.ok(chatAdvisorService.listarHistorial(branchId));
    }

    @GetMapping("/negocio/{businessId}/demanda-insatisfecha")
    public ResponseEntity<List<ConsultaAsesor>> demandaInsatisfecha(
            @PathVariable UUID businessId,
            HttpServletRequest httpRequest) {
        tenantAccessGuard.validarAccesoNegocio(httpRequest, businessId, false);
        return ResponseEntity.ok(chatAdvisorService.listarDemandaInsatisfecha(businessId));
    }
}