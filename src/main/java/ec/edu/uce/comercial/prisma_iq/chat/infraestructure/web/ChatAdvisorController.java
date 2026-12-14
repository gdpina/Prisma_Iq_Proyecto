package ec.edu.uce.comercial.prisma_iq.chat.infraestructure.web;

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

    public ChatAdvisorController(ChatAdvisorService chatAdvisorService) {
        this.chatAdvisorService = chatAdvisorService;
    }

    @PostMapping("/asesor")
    public ResponseEntity<RespuestaFastApiAsesorDto> consultar(@Valid @RequestBody PedirAsesoriaPublicaDto request) {
        return ResponseEntity.ok(chatAdvisorService.procesarConsulta(request));
    }

    @GetMapping("/sucursal/{branchId}/historial")
    public ResponseEntity<List<ConsultaAsesor>> historial(@PathVariable UUID branchId) {
        return ResponseEntity.ok(chatAdvisorService.listarHistorial(branchId));
    }

    @GetMapping("/negocio/{businessId}/demanda-insatisfecha")
    public ResponseEntity<List<ConsultaAsesor>> demandaInsatisfecha(@PathVariable UUID businessId) {
        return ResponseEntity.ok(chatAdvisorService.listarDemandaInsatisfecha(businessId));
    }
}