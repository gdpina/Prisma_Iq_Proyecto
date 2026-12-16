package ec.edu.uce.comercial.prisma_iq.chat.infraestructure.client;

import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import ec.edu.uce.comercial.prisma_iq.chat.application.dto.RespuestaFastApiAsesorDto;
import ec.edu.uce.comercial.prisma_iq.chat.application.dto.SolicitudFastApiAsesorDto;
import ec.edu.uce.comercial.prisma_iq.chat.domain.port.AiAdvisorClientPort;

/**
 * Adaptador HTTP/JSON que consume el endpoint privado POST /ai/v1/asesor de Fabricio.
 */
@Component
public class FastApiAdvisorClientImpl implements AiAdvisorClientPort {

    private static final Logger log = LoggerFactory.getLogger(FastApiAdvisorClientImpl.class);
    private final RestClient aiRestClient;

    public FastApiAdvisorClientImpl(RestClient aiRestClient) {
        this.aiRestClient = aiRestClient;
    }

    @Override
    public RespuestaFastApiAsesorDto consultarAsesor(SolicitudFastApiAsesorDto solicitud) {
        try {
            return aiRestClient.post()
                    .uri("/ai/v1/asesor")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(solicitud)
                    .retrieve()
                    .body(RespuestaFastApiAsesorDto.class);
        } catch (Exception ex) {
            // Respuesta controlada si el servicio FastAPI de Fabricio aún no está activo
            log.warn("Fallo al consultar /ai/v1/asesor: {}", ex.getMessage());
            return new RespuestaFastApiAsesorDto(
                    solicitud.conversationId(),
                    "service_unavailable",
                    "El asesor inteligente no está disponible en este momento. Intenta nuevamente en unos segundos.",
                    List.of(),
                    List.of(),
                    "unverified",
                    List.of(),
                    List.of(),
                    List.of("Servicio de IA temporalmente inaccesible."));
        }
    }
}