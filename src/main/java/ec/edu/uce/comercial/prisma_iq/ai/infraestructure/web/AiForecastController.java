package ec.edu.uce.comercial.prisma_iq.ai.infraestructure.web;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ec.edu.uce.comercial.prisma_iq.ai.application.AiForecastService;
import ec.edu.uce.comercial.prisma_iq.ai.application.dto.PedirPronosticoPublicoDto;
import ec.edu.uce.comercial.prisma_iq.ai.application.dto.RespuestaPronosticoDto;

/**
 * Expone el endpoint público acordado en la Sección 05 del Plan Técnico:
 * POST /api/v1/ia/pronosticos
 */
@RestController
@RequestMapping("/api/v1/ia")
public class AiForecastController {

    private final AiForecastService aiForecastService;

    public AiForecastController(AiForecastService aiForecastService) {
        this.aiForecastService = aiForecastService;
    }

    @PostMapping("/pronosticos")
    public ResponseEntity<RespuestaPronosticoDto> generarPronostico(
            @Valid @RequestBody PedirPronosticoPublicoDto request) {
        return ResponseEntity.ok(aiForecastService.obtenerPronostico(request));
    }
}